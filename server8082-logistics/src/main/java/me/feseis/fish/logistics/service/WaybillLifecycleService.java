package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.LogisticsSmsClient;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.support.PickupPhotoStorage;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.support.WaybillStatusGuard;
import me.feseis.fish.logistics.vo.waybill.WaybillDeliverReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillOperationRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPickupVerifyReqVO;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.WaybillPickupEvidenceMapper;
import me.feseis.fish.logistics.mapper.WaybillReturnMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskActiveItemRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 运单末端动作：揽收、签收、投递失败。全部要求在职员工。
 */
@Service
@RequiredArgsConstructor
public class WaybillLifecycleService {

    private static final int STATUS_PENDING_PICKUP = 1;
    private static final int STATUS_DELIVERING = 4;
    private static final int STATUS_INBOUND = 10;

    private static final int PAY_STATUS_PAID = 1;
    private static final int PAY_STATUS_COLLECT = 2;
    private static final int PAY_METHOD_PREPAID = 1;
    private static final int PAY_METHOD_COLLECT = 2;

    private static final int STAFF_ROLE_COURIER = 1;
    private static final int SITE_TYPE_BUSINESS = 1;

    private static final int OP_STAFF = 2;    private static final int TRACE_PICKUP = 1;
    private static final int TRACE_DELIVERING = 4;
    private static final int TRACE_DELIVER_FAIL = 5;
    private static final int TRACE_SIGN_SELF = 6;
    private static final int TRACE_SIGN_OTHER = 11;
    private static final int TRACE_RETURN_SIGN = 10;

    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int BIZ_TYPE_RETURN_FEE = 5;
    private static final int PAY_CHANNEL_MOCK = 1;
    private static final int PAY_CHANNEL_ALIPAY = 2;

    private final WaybillMapper waybillMapper;
    private final WaybillPickupEvidenceMapper pickupEvidenceMapper;
    private final WaybillReturnMapper waybillReturnMapper;
    private final PickupPhotoStorage pickupPhotoStorage;
    private final RoutingMapper routingMapper;
    private final SiteMapper siteMapper;
    private final WaybillTraceService traceService;
    private final WaybillStatusGuard statusGuard;
    private final StaffGuard staffGuard;
    private final LogisticsSmsClient smsClient;
    private final WaybillStateMachine stateMachine;
    private final PaymentClient paymentClient;
    private final DeliveryTaskGuard deliveryTaskGuard;
    private final ReceiverCodeGuard receiverCodeGuard;

    @Transactional
    public WaybillOperationRespVO verifyPickup(String accountId, String waybillId,
                                               WaybillPickupVerifyReqVO req) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持揽收");
        }

        WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        statusGuard.require(waybill.getStatus(), STATUS_PENDING_PICKUP);
        boolean paid = Integer.valueOf(PAY_STATUS_PAID).equals(waybill.getPayStatus());
        boolean collect = Integer.valueOf(PAY_STATUS_COLLECT).equals(waybill.getPayStatus());
        if (!paid && !collect) {
            throw BizException.of(ErrorCode.PAYMENT_REQUIRED, "该运单尚未支付，不能揽收");
        }
        if (waybill.getPickupCode() == null || !waybill.getPickupCode().equals(req.pickupCode().trim())) {
            throw BizException.of(ErrorCode.PICKUP_CODE_INVALID);
        }

        String siteId = routingMapper.findCoveringSiteId(waybill.getSenderAdcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "寄件地址暂无网点覆盖"));
        if (!siteId.equals(staff.getLogisticsSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不属于你的网点");
        }

        String photoPath = pickupPhotoStorage.store(waybill.getWaybillId(), req.photoBase64());
        WaybillState to;
        try {
            pickupEvidenceMapper.insert(waybill.getWaybillId(), waybill.getWaybillNo(), photoPath,
                    staff.getLogisticsStaffId(), staff.getStaffName());
            to = stateMachine.fire(waybill, WaybillEvent.PICKUP);
            if (waybillMapper.updatePickedInfo(waybill.getWaybillId(), siteId, LocalDateTime.now()) != 1) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单状态已变更，请刷新后重试");
            }
            traceService.write(waybill.getWaybillId(), OP_STAFF, staff.getLogisticsStaffId(),
                    staff.getStaffName(), TRACE_PICKUP, to.status());
        } catch (RuntimeException e) {
            pickupPhotoStorage.delete(photoPath);
            throw e;
        }

        String senderPhone = waybill.getSenderPhone();
        String waybillNo = waybill.getWaybillNo();
        afterCommit(() -> smsClient.sendPickupNotice(senderPhone, waybillNo, waybillId));

        return new WaybillOperationRespVO(waybill.getWaybillId(), waybill.getWaybillNo(), to.status());
    }

    /** 到件开始派送：本站覆盖收件地且运单在本站暂存，10 → 4。 */
    @Transactional
    public WaybillOperationRespVO startDelivery(String accountId, String waybillId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持派送");
        }

        WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        statusGuard.require(waybill.getStatus(), STATUS_INBOUND);
        if (!staff.getLogisticsSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不在你的网点");
        }
        String coveringSiteId = routingMapper.findCoveringSiteId(waybill.getReceiverAdcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "收件地址暂无网点覆盖"));
        if (!coveringSiteId.equals(staff.getLogisticsSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不属于你的网点派送");
        }

        WaybillState to = startForDeliveryTask(waybill, staff);
        return new WaybillOperationRespVO(waybillId, waybill.getWaybillNo(), to.status());
    }

    /** 派送任务开始时逐票调用；调用方已完成网点与覆盖校验。退回票不迁移运输阶段。 */
    public WaybillState startForDeliveryTask(WaybillRow waybill, StaffRow staff) {
        int bizStatus = waybill.getBizStatus() == null ? 0 : waybill.getBizStatus();
        if (bizStatus != 0) {
            return WaybillState.of(waybill);
        }
        WaybillState to = stateMachine.fire(waybill, WaybillEvent.START_DELIVERY);
        traceService.write(waybill.getWaybillId(), OP_STAFF, staff.getLogisticsStaffId(),
                staff.getStaffName(), TRACE_DELIVERING, to, staff.getLogisticsSiteId(),
                LocalDateTime.now());
        createCollectPayment(waybill);
        return to;
    }

    @Transactional
    public WaybillOperationRespVO deliver(String accountId, String waybillId, WaybillDeliverReqVO req) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持签收");
        }

        DeliveryTaskActiveItemRow taskItem = deliveryTaskGuard.requireDeliveringItem(
                waybillId, staff.getLogisticsStaffId());

        // 先无锁校验收件码：错码计数走 REQUIRES_NEW 独立事务，不能与外层 FOR UPDATE 争同一行
        WaybillRow snapshot = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        verifyReceiverCodeBeforeLock(snapshot, req);

        WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        statusGuard.require(waybill.getStatus(), STATUS_DELIVERING);
        int bizStatus = waybill.getBizStatus() == null ? 0 : waybill.getBizStatus();
        if (bizStatus != 0) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "该运单不是正向派送");
        }
        int exceptionStatus = waybill.getExceptionStatus() == null ? 0 : waybill.getExceptionStatus();
        if (exceptionStatus != 0) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单已登记异常，不能签收");
        }
        if (!staff.getLogisticsSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不在你的网点");
        }
        String coveringSiteId = routingMapper.findCoveringSiteId(waybill.getReceiverAdcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "收件地址暂无网点覆盖"));
        if (!coveringSiteId.equals(staff.getLogisticsSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不属于你的网点派送");
        }
        verifyReceiverCodeAfterLock(waybill, req);

        int signType = req.signType();
        if (signType == 2 && (isBlank(req.signName()) || isBlank(req.signPhone()))) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "他人代收必须填写姓名与手机号");
        }

        WaybillState to = stateMachine.fire(waybill, WaybillEvent.SIGN);
        if (waybillMapper.updateDeliveredInfo(waybillId, signType,
                req.signName(), req.signPhone(), LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单状态已变更，请刷新后重试");
        }
        if (Integer.valueOf(PAY_METHOD_PREPAID).equals(waybill.getPayMethod())) {
            waybillMapper.resetReceiverCodeFail(waybillId);
        }

        int action = signType == 2 ? TRACE_SIGN_OTHER : TRACE_SIGN_SELF;
        traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                action, to.status());
        deliveryTaskGuard.markSigned(taskItem);

        String senderPhone = waybill.getSenderPhone();
        String receiverPhone = waybill.getReceiverPhone();
        String signerName = req.signName();
        int signMode = signType;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendSignNotices(senderPhone, receiverPhone, signerName, signMode,
                            waybill.getWaybillNo(), waybillId);
                }
            });
        } else {
            sendSignNotices(senderPhone, receiverPhone, signerName, signMode,
                    waybill.getWaybillNo(), waybillId);
        }

        return new WaybillOperationRespVO(waybillId, waybill.getWaybillNo(), to.status());
    }

    /** 退回签收：退回运单到达寄件网点后，由该网点快递员签收，置 biz=3 并回写退回单完成时间。 */
    @Transactional
    public WaybillOperationRespVO returnSign(String accountId, String waybillId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持退回签收");
        }

        DeliveryTaskActiveItemRow taskItem = deliveryTaskGuard.requireDeliveringItem(
                waybillId, staff.getLogisticsStaffId());

        WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        if (!Integer.valueOf(2).equals(waybill.getBizStatus())) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                    "该运单不是退回中，不能退回签收");
        }
        statusGuard.require(waybill.getStatus(), STATUS_INBOUND);
        if (!staff.getLogisticsSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不在你的网点");
        }
        String coveringSiteId = routingMapper.findCoveringSiteId(waybill.getSenderAdcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "寄件地址暂无网点覆盖"));
        if (!coveringSiteId.equals(staff.getLogisticsSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "退回目的地不是你的网点");
        }

        WaybillState to = stateMachine.fire(waybill, WaybillEvent.RETURN_SIGN);
        waybillReturnMapper.markCompleted(waybillId, LocalDateTime.now());
        traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                TRACE_RETURN_SIGN, to, staff.getLogisticsSiteId(), LocalDateTime.now());
        createReturnFeePayment(waybill);
        deliveryTaskGuard.markSigned(taskItem);

        String returnSignPhone = waybill.getSenderPhone();
        String returnSignWaybillNo = waybill.getWaybillNo();
        afterCommit(() -> smsClient.sendReturnSignNotice(returnSignPhone, returnSignWaybillNo,
                waybillId));

        return new WaybillOperationRespVO(waybillId, waybill.getWaybillNo(), to.status());
    }

    /** 到付运单进入派送时建 48 小时到付单；失败抛出，回滚派送状态以便重试。 */
    private void createCollectPayment(WaybillRow waybill) {
        if (!Integer.valueOf(PAY_METHOD_COLLECT).equals(waybill.getPayMethod())) {
            return;
        }
        paymentClient.createOrder(BIZ_TYPE_WAYBILL, waybill.getWaybillId(),
                waybill.getTotalAmount(), PAY_CHANNEL_ALIPAY, PAY_METHOD_COLLECT,
                null, waybill.getReceiverPhone());
    }

    /** 退回签收后按原运费建欠费单，向寄件人收取；失败抛出，回滚签收以便重试。 */
    private void createReturnFeePayment(WaybillRow waybill) {
        String returnId = waybillReturnMapper.findLatestIdByWaybill(waybill.getWaybillId())
                .orElse(null);
        if (returnId == null) {
            return;
        }
        paymentClient.createOrder(BIZ_TYPE_RETURN_FEE, returnId, waybill.getFreightAmount(),
                PAY_CHANNEL_MOCK, PAY_METHOD_COLLECT,
                waybill.getAuthAccountId(), waybill.getSenderPhone());
    }

    /** 投递失败不改变状态，只留轨迹；多次失败后由员工改用异常标记。 */
    @Transactional
    public WaybillOperationRespVO deliverFail(String accountId, String waybillId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持投递失败");
        }

        DeliveryTaskActiveItemRow taskItem = deliveryTaskGuard.requireDeliveringItem(
                waybillId, staff.getLogisticsStaffId());
        WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        int bizStatus = waybill.getBizStatus() == null ? 0 : waybill.getBizStatus();
        if (bizStatus == 0) {
            statusGuard.require(waybill.getStatus(), STATUS_DELIVERING);
        } else if (bizStatus == 2) {
            statusGuard.require(waybill.getStatus(), STATUS_INBOUND);
        } else {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                    "该运单当前业务状态不能派送");
        }
        if (!staff.getLogisticsSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不在你的网点");
        }
        if (bizStatus == 2) {
            String coveringSiteId = routingMapper.findCoveringSiteId(waybill.getSenderAdcode())
                    .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                            "寄件地址暂无网点覆盖"));
            if (!coveringSiteId.equals(staff.getLogisticsSiteId())) {
                throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "退回目的地不是你的网点");
            }
        } else {
            String coveringSiteId = routingMapper.findCoveringSiteId(waybill.getReceiverAdcode())
                    .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                            "收件地址暂无网点覆盖"));
            if (!coveringSiteId.equals(staff.getLogisticsSiteId())) {
                throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该运单不属于你的网点派送");
            }
        }

        int statusAfter = waybill.getStatus();
        traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                TRACE_DELIVER_FAIL, statusAfter);
        deliveryTaskGuard.markFailed(taskItem);

        String failNoticePhone = bizStatus == 2
                ? waybill.getSenderPhone() : waybill.getReceiverPhone();
        String failNoticeWaybillNo = waybill.getWaybillNo();
        afterCommit(() -> smsClient.sendDeliveryFailNotice(failNoticePhone, failNoticeWaybillNo,
                waybillId));

        return new WaybillOperationRespVO(waybillId, waybill.getWaybillNo(), statusAfter);
    }

    /** 锁定前校验：错码在无锁读下计数，避免与外层 FOR UPDATE 自锁。 */
    private void verifyReceiverCodeBeforeLock(WaybillRow waybill, WaybillDeliverReqVO req) {
        int exceptionStatus = waybill.getExceptionStatus() == null
                ? 0 : waybill.getExceptionStatus();
        if (!requiresReceiverCode(waybill)
                || !Integer.valueOf(STATUS_DELIVERING).equals(waybill.getStatus())
                || exceptionStatus != 0) {
            return;
        }
        requireReceiverCodeNotLocked(waybill);
        String input = req.receiverCode() == null ? "" : req.receiverCode().trim();
        if (waybill.getReceiverCode().equals(input)) {
            return;
        }
        int failCount = waybill.getReceiverCodeFailCount() == null
                ? 0 : waybill.getReceiverCodeFailCount();
        ReceiverCodeGuard.FailureResult result =
                receiverCodeGuard.recordFailure(waybill.getWaybillId(), failCount);
        if (result.locked()) {
            throw BizException.of(ErrorCode.RECEIVER_CODE_LOCKED);
        }
        throw BizException.of(ErrorCode.RECEIVER_CODE_INVALID,
                "收件码不正确，还可尝试 " + result.remainingAttempts() + " 次");
    }

    /** 加锁后复核：防止校验后到加锁前收件码被改写或锁定。 */
    private void verifyReceiverCodeAfterLock(WaybillRow waybill, WaybillDeliverReqVO req) {
        if (!requiresReceiverCode(waybill)) {
            return;
        }
        requireReceiverCodeNotLocked(waybill);
        String input = req.receiverCode() == null ? "" : req.receiverCode().trim();
        if (!waybill.getReceiverCode().equals(input)) {
            throw BizException.of(ErrorCode.RECEIVER_CODE_INVALID);
        }
    }

    private static boolean requiresReceiverCode(WaybillRow waybill) {
        int bizStatus = waybill.getBizStatus() == null ? 0 : waybill.getBizStatus();
        return bizStatus == 0
                && Integer.valueOf(PAY_METHOD_PREPAID).equals(waybill.getPayMethod())
                && waybill.getReceiverCode() != null
                && !waybill.getReceiverCode().isBlank();
    }

    private void requireReceiverCodeNotLocked(WaybillRow waybill) {
        if (!Integer.valueOf(PAY_METHOD_PREPAID).equals(waybill.getPayMethod())) {
            return;
        }
        if (waybill.getReceiverCode() == null || waybill.getReceiverCode().isBlank()) {
            return;
        }
        if (waybill.getReceiverCodeLockedUntil() != null
                && waybill.getReceiverCodeLockedUntil().isAfter(LocalDateTime.now())) {
            throw BizException.of(ErrorCode.RECEIVER_CODE_LOCKED);
        }
    }

    private void sendSignNotices(String senderPhone, String receiverPhone, String signerName,
                                 int signType, String waybillNo, String waybillId) {
        smsClient.sendSignNotice(senderPhone, waybillNo, waybillId);
        if (signType == 2 && signerName != null && !signerName.isBlank()) {
            smsClient.sendProxySignNotice(receiverPhone, waybillNo, signerName, waybillId);
        }
    }

    /** 短信为旁路通知：事务提交后发送，无事务同步时直接执行。 */
    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
