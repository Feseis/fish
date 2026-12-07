package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.AuthClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.ApprovalMapper;
import me.feseis.fish.logistics.mapper.EventOutboxMapper;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillInsuranceMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.WaybillReturnMapper;
import me.feseis.fish.logistics.mapper.model.ApprovalRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.WaybillCancelRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.state.WaybillTransitionTable;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.vo.waybill.WaybillCancelReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCancelRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 运单取消。两阶段（D-105/D-106）：
 * 1) 未封单的 1/2/10 立即生效，只改 biz_status 与 route_direction，status 保持运输阶段；
 * 2) 10已封单、3运输中只写待生效取消，运单与交接单不动，下一站入站后再生效。
 * 只有取消前实际处于待揽收的取消写支付终止事件；2已揽收及以后不退款。
 * 异常挂起（exception_status=1）时拒绝取消。
 */
@Service
@RequiredArgsConstructor
public class WaybillCancelService {

    private static final int STATUS_PENDING_PICKUP = 1;
    private static final int STATUS_PICKED = 2;
    private static final int STATUS_IN_TRANSIT = 3;
    private static final int STATUS_DELIVERING = 4;
    private static final int STATUS_INBOUND = 10;

    private static final int BIZ_NORMAL = 0;

    private static final int CANCEL_PENDING = 1;
    private static final int CANCEL_EFFECTIVE = 2;

    private static final int OP_SYSTEM = 1;
    private static final int OP_STAFF = 2;
    private static final int OP_USER = 4;

    private static final int TRACE_CANCEL = 8;
    private static final int RETURN_REASON_CANCEL = 7;
    private static final int CANCEL_REASON_PAYMENT_TIMEOUT = 8;

    private static final int APPROVAL_PASSED = 2;
    private static final int BIZ_TYPE_CANCEL = 2;
    private static final int EVENT_TARGET_PAYMENT = 3;
    private static final int EVENT_TYPE_BIZ_TERMINATED = 3;

    private final WaybillMapper waybillMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final WaybillInsuranceMapper waybillInsuranceMapper;
    private final ApprovalMapper approvalMapper;
    private final WaybillReturnMapper waybillReturnMapper;
    private final EventOutboxMapper eventOutboxMapper;
    private final HandoverMapper handoverMapper;
    private final RoutingMapper routingMapper;
    private final WaybillTraceService traceService;
    private final WaybillStateMachine stateMachine;
    private final StaffGuard staffGuard;
    private final AuthClient authClient;
    private final ClaimService claimService;
    private final DeliveryTaskGuard deliveryTaskGuard;
    private final TransactionTemplate transactionTemplate;

    public WaybillCancelRespVO cancel(String accountId, String waybillId, WaybillCancelReqVO req) {
        WaybillRow snapshot = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));

        StaffRow staff = staffGuard.findOnDuty(accountId).orElse(null);
        boolean isOwner = accountId.equals(snapshot.getAuthAccountId());
        if (staff == null && !isOwner) {
            throw BizException.of(ErrorCode.WAYBILL_NOT_FOUND);
        }
        requireCancellable(snapshot);

        int operatorType = staff != null ? OP_STAFF : OP_USER;
        String operatorId = staff != null ? staff.getLogisticsStaffId() : accountId;
        String operatorName = staff != null ? staff.getStaffName() : snapshot.getSenderName();

        String cancelId = UUID.randomUUID().toString();
        if (staff == null && snapshot.getStatus() != STATUS_PENDING_PICKUP) {
            authClient.auditWaybillCancel(cancelId, waybillId, req.cancelReasonId(),
                    snapshot.getStatus(), operatorType, operatorId);
        }

        return transactionTemplate.execute(tx -> doCancel(cancelId, waybillId, req,
                operatorType, operatorId, operatorName));
    }

    /**
     * 支付超时系统收口：只处理待揽收、未支付、未取消、无异常的运单。
     * 已支付或已取消直接返回 false，供事件重复投递时幂等跳过。
     */
    public boolean timeoutCancel(String waybillId) {
        return Boolean.TRUE.equals(transactionTemplate.execute(tx -> doTimeoutCancel(waybillId)));
    }

    private boolean doTimeoutCancel(String waybillId) {
        WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId).orElse(null);
        if (locked == null) {
            return false;
        }
        if (!Integer.valueOf(0).equals(locked.getPayStatus())
                || !Integer.valueOf(STATUS_PENDING_PICKUP).equals(locked.getStatus())) {
            return false;
        }
        int bizStatus = locked.getBizStatus() == null ? BIZ_NORMAL : locked.getBizStatus();
        if (bizStatus != BIZ_NORMAL || Integer.valueOf(1).equals(locked.getExceptionStatus())) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        int applyRound = waybillCancelMapper.countByWaybillId(waybillId) + 1;
        WaybillCancelReqVO req = new WaybillCancelReqVO(
                CANCEL_REASON_PAYMENT_TIMEOUT, "支付超时自动取消");
        WaybillState to = stateMachine.fire(locked, WaybillEvent.CANCEL,
                WaybillTransitionTable.VARIANT_ORIGIN);

        String cancelId = UUID.randomUUID().toString();
        insertCancel(cancelId, waybillId, applyRound, req, OP_SYSTEM, null, "系统",
                locked.getStatus(), CANCEL_EFFECTIVE, now);
        insertApproval(cancelId, req, OP_SYSTEM, null, "系统", now, "支付超时自动取消");
        traceService.write(waybillId, OP_SYSTEM, null, "系统", TRACE_CANCEL, to, null, now);
        waybillInsuranceMapper.markCancelled(waybillId, now);
        return true;
    }

    /**
     * 入站完成后调用，必须处于入站事务内。命中待生效取消则执行 CANCEL_EFFECT：
     * 寄件网点置 biz=1，其他网点置 biz=2 并写退回单；不写支付事件。
     *
     * @param inbound 入站后的状态，必须已是 (10, 0, 0, 1)
     * @return 取消生效后的状态；没有待生效取消时返回空
     */
    public Optional<WaybillState> applyPending(WaybillRow waybill, WaybillState inbound,
                                               String siteId, LocalDateTime occurredAt) {
        Optional<WaybillCancelRow> found = waybillCancelMapper.findPendingForUpdate(waybill.getWaybillId());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        WaybillCancelRow pending = found.get();
        if (inbound.status() != STATUS_INBOUND || inbound.bizStatus() != BIZ_NORMAL) {
            waybillCancelMapper.markInvalid(pending.getWaybillCancelId(),
                    "运单已进入其它业务分支，取消未生效");
            return Optional.empty();
        }

        String variant = isOriginSite(waybill.getSenderAdcode(), siteId)
                ? WaybillTransitionTable.VARIANT_ORIGIN
                : WaybillTransitionTable.VARIANT_RETURN;
        WaybillState to = stateMachine.fire(inbound, waybill.getWaybillId(),
                WaybillEvent.CANCEL_EFFECT, variant);

        if (WaybillTransitionTable.VARIANT_RETURN.equals(variant)) {
            waybillReturnMapper.insert(UUID.randomUUID().toString(), waybill.getWaybillId(),
                    RETURN_REASON_CANCEL, "取消联动退回",
                    pending.getOperatorType(), pending.getOperatorId(), pending.getOperatorName(),
                    STATUS_INBOUND);
        }

        traceService.write(waybill.getWaybillId(), pending.getOperatorType(), pending.getOperatorId(),
                pending.getOperatorName(), TRACE_CANCEL, to, null, occurredAt);

        if (waybillCancelMapper.markEffective(pending.getWaybillCancelId(), occurredAt) != 1) {
            throw BizException.of(ErrorCode.INTERNAL, "取消生效失败");
        }
        waybillInsuranceMapper.markCancelled(waybill.getWaybillId(), occurredAt);
        return Optional.of(to);
    }

    private WaybillCancelRespVO doCancel(String cancelId,
                                         String waybillId,
                                         WaybillCancelReqVO req,
                                         int operatorType,
                                         String operatorId,
                                         String operatorName) {
        WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        requireCancellable(locked);

        if (waybillCancelMapper.findPendingForUpdate(waybillId).isPresent()) {
            return response(locked, true);
        }

        LocalDateTime now = LocalDateTime.now();
        int applyRound = waybillCancelMapper.countByWaybillId(waybillId) + 1;

        if (isCommitted(locked)) {
            insertCancel(cancelId, waybillId, applyRound, req, operatorType, operatorId, operatorName,
                    locked.getStatus(), CANCEL_PENDING, null);
            insertApproval(cancelId, req, operatorType, operatorId, operatorName, now,
                    "占位接口自动通过");
            return response(locked, true);
        }

        String variant = resolveVariant(locked);
        WaybillState to = stateMachine.fire(locked, WaybillEvent.CANCEL, variant);

        insertCancel(cancelId, waybillId, applyRound, req, operatorType, operatorId, operatorName,
                locked.getStatus(), CANCEL_EFFECTIVE, now);
        insertApproval(cancelId, req, operatorType, operatorId, operatorName, now, "占位接口自动通过");

        if (WaybillTransitionTable.VARIANT_RETURN.equals(variant)) {
            waybillReturnMapper.insert(UUID.randomUUID().toString(), waybillId,
                    RETURN_REASON_CANCEL, "运单取消联动退回",
                    operatorType, operatorId, operatorName, locked.getStatus());
        }

        traceService.write(waybillId, operatorType, operatorId, operatorName,
                TRACE_CANCEL, to, null, now);
        waybillInsuranceMapper.markCancelled(waybillId, now);

        if (locked.getStatus() == STATUS_PENDING_PICKUP) {
            String eventId = EVENT_TYPE_BIZ_TERMINATED + ":" + BIZ_TYPE_CANCEL + ":" + cancelId + ":" + waybillId;
            eventOutboxMapper.insert(eventId, EVENT_TARGET_PAYMENT, EVENT_TYPE_BIZ_TERMINATED,
                    BIZ_TYPE_CANCEL, cancelId, waybillId);
        }

        return new WaybillCancelRespVO(waybillId, locked.getWaybillNo(),
                to.status(), to.bizStatus(), false);
    }

    /** 已封单的 10 与 3运输中只受理不立即改状态。 */
    private boolean isCommitted(WaybillRow waybill) {
        if (waybill.getStatus() == STATUS_IN_TRANSIT) {
            return true;
        }
        if (waybill.getStatus() == STATUS_INBOUND) {
            return handoverMapper.countActiveItem(waybill.getWaybillId()) > 0;
        }
        return false;
    }

    /** 已揽收或已入站且不在寄件网点时走退回分支，其余取消只置已取消。 */
    private String resolveVariant(WaybillRow waybill) {
        if (waybill.getStatus() == STATUS_PICKED) {
            return WaybillTransitionTable.VARIANT_RETURN;
        }
        if (waybill.getStatus() == STATUS_INBOUND
                && !isOriginSite(waybill.getSenderAdcode(), waybill.getCurrentSiteId())) {
            return WaybillTransitionTable.VARIANT_RETURN;
        }
        return WaybillTransitionTable.VARIANT_ORIGIN;
    }

    private boolean isOriginSite(String senderAdcode, String siteId) {
        if (siteId == null) {
            return false;
        }
        return routingMapper.findCoveringSiteId(senderAdcode)
                .map(siteId::equals)
                .orElse(false);
    }

    private void requireCancellable(WaybillRow waybill) {
        deliveryTaskGuard.rejectIfPendingOccupied(waybill.getWaybillId());
        if (claimService.hasBlockingClaim(waybill.getWaybillId())) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "理赔处理中，暂不支持取消");
        }
        if (Integer.valueOf(1).equals(waybill.getExceptionStatus())) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "异常处理中，暂不支持取消");
        }
        int bizStatus = waybill.getBizStatus() == null ? BIZ_NORMAL : waybill.getBizStatus();
        if (bizStatus != BIZ_NORMAL) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "当前状态不支持取消");
        }
        int status = waybill.getStatus() == null ? 0 : waybill.getStatus();
        if (status == STATUS_DELIVERING) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "派送中不支持取消");
        }
        if (status != STATUS_PENDING_PICKUP && status != STATUS_PICKED
                && status != STATUS_IN_TRANSIT && status != STATUS_INBOUND) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "当前状态不支持取消");
        }
    }

    private static WaybillCancelRespVO response(WaybillRow row, boolean pending) {
        return new WaybillCancelRespVO(row.getWaybillId(), row.getWaybillNo(), row.getStatus(),
                row.getBizStatus() == null ? BIZ_NORMAL : row.getBizStatus(), pending);
    }

    private void insertCancel(String cancelId,
                              String waybillId,
                              int applyRound,
                              WaybillCancelReqVO req,
                              int operatorType,
                              String operatorId,
                              String operatorName,
                              int statusBefore,
                              int status,
                              LocalDateTime cancelledAt) {
        WaybillCancelRow cancel = new WaybillCancelRow();
        cancel.setWaybillCancelId(cancelId);
        cancel.setWaybillId(waybillId);
        cancel.setApplyRound(applyRound);
        cancel.setCancelReasonId(req.cancelReasonId());
        cancel.setCancelRemark(req.cancelRemark());
        cancel.setOperatorType(operatorType);
        cancel.setOperatorId(operatorId);
        cancel.setOperatorName(operatorName);
        cancel.setStatusBefore(statusBefore);
        cancel.setStatus(status);
        cancel.setCancelledAt(cancelledAt);
        cancel.setInvalidReason(null);
        waybillCancelMapper.insert(cancel);
    }

    private void insertApproval(String cancelId,
                                WaybillCancelReqVO req,
                                int operatorType,
                                String operatorId,
                                String operatorName,
                                LocalDateTime now,
                                String auditRemark) {
        ApprovalRow approval = new ApprovalRow();
        approval.setApprovalId(UUID.randomUUID().toString());
        approval.setBizType(BIZ_TYPE_CANCEL);
        approval.setBizId(cancelId);
        approval.setStatus(APPROVAL_PASSED);
        approval.setApplyOperatorType(operatorType);
        approval.setApplyOperatorId(operatorId);
        approval.setApplyOperatorName(operatorName);
        approval.setApplyRemark(req.cancelRemark());
        approval.setAuditOperatorType(OP_SYSTEM);
        approval.setAuditOperatorName("系统审核");
        approval.setAuditRemark(auditRemark);
        approval.setAuditedAt(now);
        approvalMapper.insert(approval);
    }
}
