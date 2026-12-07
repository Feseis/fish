package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.config.properties.PickupProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.support.WaybillStatusGuard;
import me.feseis.fish.logistics.vo.staff.BatchPickupRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillOperationRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 演示隐藏入口：一键揽收本网点全部待揽收，跳过发货码与身份证照片，不写证据。
 * 逐票独立事务，单票失败不中断；成功票按开关继续自动到达入站。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchPickupService {

    private static final int MAX_BATCH = 200;
    private static final int STATUS_PENDING_PICKUP = 1;
    private static final int PAY_STATUS_PAID = 1;
    private static final int PAY_STATUS_COLLECT = 2;
    private static final int STAFF_ROLE_COURIER = 1;
    private static final int SITE_TYPE_BUSINESS = 1;
    private static final int OP_STAFF = 2;
    private static final int TRACE_PICKUP = 1;

    private final PickupProperties properties;
    private final StaffMapper staffMapper;
    private final SiteMapper siteMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillStatusGuard statusGuard;
    private final WaybillStateMachine stateMachine;
    private final WaybillTraceService traceService;
    private final PickupArrivalService pickupArrivalService;
    private final TransactionTemplate transactionTemplate;

    public BatchPickupRespVO pickupAll(String accountId) {
        if (!properties.batchAllEnabled()) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "一键揽收未开启");
        }
        StaffRow staff = staffMapper.findOnDutyByAccountId(accountId)
                .orElseThrow(() -> BizException.of(ErrorCode.STAFF_FORBIDDEN));
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持揽收");
        }

        List<BatchPickupRespVO.Item> picked = new ArrayList<>();
        List<BatchPickupRespVO.Failure> failures = new ArrayList<>();
        List<WaybillRow> candidates = waybillMapper.listPickupBySite(
                site.getSiteId(), null, 0, MAX_BATCH);
        for (WaybillRow candidate : candidates) {
            try {
                WaybillOperationRespVO result = pickupOne(candidate.getWaybillId(), staff,
                        site.getSiteId());
                Integer status = pickupArrivalService.autoInboundIfEnabled(
                        result.waybillId(), result.waybillNo());
                picked.add(new BatchPickupRespVO.Item(result.waybillId(), result.waybillNo(),
                        status == null ? result.status() : status));
            } catch (RuntimeException e) {
                log.warn("一键揽收单票失败 waybillNo={}", candidate.getWaybillNo(), e);
                String message = e instanceof BizException && e.getMessage() != null
                        ? e.getMessage() : "单票揽收失败";
                failures.add(new BatchPickupRespVO.Failure(candidate.getWaybillNo(), message));
            }
        }
        return new BatchPickupRespVO(site.getSiteCode(), site.getSiteName(),
                picked.size(), failures.size(), picked, failures);
    }

    private WaybillOperationRespVO pickupOne(String waybillId, StaffRow staff, String siteId) {
        WaybillOperationRespVO result = transactionTemplate.execute(tx -> {
            WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
            statusGuard.require(waybill.getStatus(), STATUS_PENDING_PICKUP);
            boolean paid = Integer.valueOf(PAY_STATUS_PAID).equals(waybill.getPayStatus());
            boolean collect = Integer.valueOf(PAY_STATUS_COLLECT).equals(waybill.getPayStatus());
            if (!paid && !collect) {
                throw BizException.of(ErrorCode.PAYMENT_REQUIRED, "该运单尚未支付，不能揽收");
            }
            WaybillState to = stateMachine.fire(waybill, WaybillEvent.PICKUP);
            if (waybillMapper.updatePickedInfo(waybillId, siteId, LocalDateTime.now()) != 1) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单状态已变更，请刷新后重试");
            }
            traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(),
                    staff.getStaffName(), TRACE_PICKUP, to.status());
            return new WaybillOperationRespVO(waybillId, waybill.getWaybillNo(), to.status());
        });
        if (result == null) {
            throw BizException.of(ErrorCode.INTERNAL, "揽收失败");
        }
        return result;
    }
}
