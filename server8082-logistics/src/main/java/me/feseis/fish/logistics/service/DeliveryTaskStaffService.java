package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.client.LogisticsSmsClient;
import me.feseis.fish.logistics.config.properties.DeliveryProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.DeliveryTaskMapper;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskListRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.vo.waybill.WaybillDeliverReqVO;
import me.feseis.fish.logistics.vo.workbench.BatchDeliveryRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 员工端派送任务：列表、详情、开始与结束。开始派送逐票迁移状态并给寄付票发收件码。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryTaskStaffService {

    private static final int STAFF_ROLE_COURIER = 1;
    private static final int SITE_TYPE_BUSINESS = 1;
    private static final int STATUS_INBOUND = 10;
    private static final int STATUS_DELIVERING = 4;
    private static final int TASK_PENDING = 0;
    private static final int TASK_DELIVERING = 1;
    private static final int TASK_COMPLETED = 2;
    private static final int PAY_METHOD_PREPAID = 1;
    private static final int BIZ_STATUS_NORMAL = 0;
    private static final int BIZ_STATUS_RETURNING = 2;

    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryTaskGuard deliveryTaskGuard;
    private final StaffGuard staffGuard;
    private final SiteMapper siteMapper;
    private final RoutingMapper routingMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final WaybillLifecycleService waybillLifecycleService;
    private final LogisticsSmsClient smsClient;
    private final DeliveryProperties deliveryProperties;
    private final WaybillMapper waybillMapper;

    public List<DeliveryTaskVO> list(String accountId) {
        StaffRow staff = requireCourier(accountId);
        return deliveryTaskMapper.listByCourier(staff.getLogisticsStaffId()).stream()
                .map(row -> DeliveryTaskService.toVO(row, List.of()))
                .toList();
    }

    public DeliveryTaskVO detail(String accountId, String deliveryTaskId) {
        StaffRow staff = requireCourier(accountId);
        DeliveryTaskListRow row = deliveryTaskMapper
                .findDetailByCourier(deliveryTaskId, staff.getLogisticsStaffId())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        return DeliveryTaskService.toVO(row, listItems(deliveryTaskId));
    }

    /** 任务 0→1；清单内 10 的票迁移到 4 并写轨迹，4 的重派票不重复迁移。 */
    @Transactional
    public DeliveryTaskVO start(String accountId, String deliveryTaskId) {
        StaffRow staff = requireCourier(accountId);
        DeliveryTaskRow task = deliveryTaskMapper.findByIdForUpdate(deliveryTaskId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        if (!staff.getLogisticsStaffId().equals(task.getCourierStaffId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该派送任务不属于你");
        }
        if (!Integer.valueOf(TASK_PENDING).equals(task.getStatus())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "仅待派送任务可开始");
        }

        List<WaybillRow> waybills = deliveryTaskMapper.listTaskWaybillsForUpdate(deliveryTaskId);
        if (waybills.isEmpty()) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "任务清单为空");
        }
        List<WaybillRow> deliverable = new ArrayList<>();
        for (WaybillRow waybill : waybills) {
            if (isBlockedByExceptionOrCancel(waybill)) {
                markSkippedQuietly(waybill.getWaybillId());
                continue;
            }
            requireDeliverable(waybill, staff);
            deliverable.add(waybill);
        }
        for (WaybillRow waybill : deliverable) {
            if (isForward(waybill)
                    && Integer.valueOf(STATUS_INBOUND).equals(waybill.getStatus())) {
                waybillLifecycleService.startForDeliveryTask(waybill, staff);
            }
        }
        if (deliveryTaskMapper.markStarted(deliveryTaskId, LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "任务状态已变更，请刷新后重试");
        }
        sendReceiverCodes(deliverable);
        // 清单全部是异常/待取消票时，开始后立即完成，避免留下空的派送中任务
        deliveryTaskGuard.completeIfAllProcessed(deliveryTaskId);
        return detail(accountId, deliveryTaskId);
    }

    /** 任务 1→2；所有票已处理（结果非空或运单异常）才允许结束；已完成时幂等返回。 */
    @Transactional
    public DeliveryTaskVO finish(String accountId, String deliveryTaskId) {
        StaffRow staff = requireCourier(accountId);
        DeliveryTaskRow task = deliveryTaskMapper.findByIdForUpdate(deliveryTaskId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        if (!staff.getLogisticsStaffId().equals(task.getCourierStaffId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该派送任务不属于你");
        }
        if (Integer.valueOf(TASK_COMPLETED).equals(task.getStatus())) {
            return detail(accountId, deliveryTaskId);
        }
        if (!Integer.valueOf(TASK_DELIVERING).equals(task.getStatus())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "仅派送中任务可结束");
        }
        int unprocessed = deliveryTaskMapper.countUnprocessed(deliveryTaskId);
        if (unprocessed > 0) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "还有 " + unprocessed + " 票未处理");
        }
        if (deliveryTaskMapper.markCompleted(deliveryTaskId, LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "任务状态已变更，请刷新后重试");
        }
        deliveryTaskMapper.releaseItems(deliveryTaskId);
        return detail(accountId, deliveryTaskId);
    }

    /**
     * 演示入口：一键签收任务内所有未处理票；全部处理完后结束任务。
     * 单票独立事务，单票失败不影响其余票。
     */
    public BatchDeliveryRespVO batchDeliver(String accountId, String deliveryTaskId) {
        if (!deliveryProperties.batchAllEnabled()) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "一键派送未开启");
        }
        DeliveryTaskVO task = detail(accountId, deliveryTaskId);
        if (!Integer.valueOf(TASK_DELIVERING).equals(task.status())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "仅派送中任务可一键派送");
        }
        int signed = 0;
        int skipped = 0;
        List<BatchDeliveryRespVO.Failure> failures = new ArrayList<>();
        for (DeliveryTaskVO.Item item : task.items()) {
            if (item.result() != null) {
                continue;
            }
            WaybillRow waybill = waybillMapper.findById(item.waybillId()).orElse(null);
            if (waybill == null) {
                failures.add(new BatchDeliveryRespVO.Failure(item.waybillNo(), "运单不存在"));
                continue;
            }
            int exceptionStatus = waybill.getExceptionStatus() == null
                    ? 0 : waybill.getExceptionStatus();
            if (exceptionStatus != 0) {
                markSkippedQuietly(item.waybillId());
                skipped++;
                continue;
            }
            try {
                if (Integer.valueOf(2).equals(item.itemType())) {
                    waybillLifecycleService.returnSign(accountId, item.waybillId());
                } else {
                    waybillLifecycleService.deliver(accountId, item.waybillId(),
                            new WaybillDeliverReqVO(1, item.receiverName(), item.receiverPhone(),
                                    waybill.getReceiverCode()));
                }
                signed++;
            } catch (RuntimeException e) {
                String message = e instanceof BizException && e.getMessage() != null
                        ? e.getMessage() : "签收失败";
                failures.add(new BatchDeliveryRespVO.Failure(item.waybillNo(), message));
            }
        }
        boolean completed = false;
        DeliveryTaskVO latest = detail(accountId, deliveryTaskId);
        if (Integer.valueOf(TASK_COMPLETED).equals(latest.status())) {
            // markSigned 在最后一票签收时已自动完成任务，不能再调用 finish。
            completed = true;
        } else if (deliveryTaskMapper.countUnprocessed(deliveryTaskId) == 0) {
            try {
                finish(accountId, deliveryTaskId);
                completed = true;
            } catch (RuntimeException e) {
                DeliveryTaskVO after = detail(accountId, deliveryTaskId);
                if (Integer.valueOf(TASK_COMPLETED).equals(after.status())) {
                    completed = true;
                } else {
                    String message = e instanceof BizException && e.getMessage() != null
                            ? e.getMessage() : "任务结束失败";
                    failures.add(new BatchDeliveryRespVO.Failure(task.deliveryTaskNo(), message));
                }
            }
        }
        return new BatchDeliveryRespVO(deliveryTaskId, signed, skipped,
                failures.size(), completed, failures);
    }

    private void requireDeliverable(WaybillRow waybill, StaffRow staff) {
        int exceptionStatus = waybill.getExceptionStatus() == null
                ? 0 : waybill.getExceptionStatus();
        if (exceptionStatus != 0
                || waybillCancelMapper.countPending(waybill.getWaybillId()) > 0) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单 " + waybill.getWaybillNo() + " 已取消、异常或待取消，不能派送");
        }
        if (!staff.getLogisticsSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单 " + waybill.getWaybillNo() + " 不在你的网点");
        }
        if (isForward(waybill)) {
            if (!Integer.valueOf(STATUS_INBOUND).equals(waybill.getStatus())
                    && !Integer.valueOf(STATUS_DELIVERING).equals(waybill.getStatus())) {
                throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                        "运单 " + waybill.getWaybillNo() + " 当前状态不能派送");
            }
            Optional<String> coveringSiteId = routingMapper
                    .findCoveringSiteId(waybill.getReceiverAdcode());
            if (coveringSiteId.isEmpty()
                    || !coveringSiteId.get().equals(staff.getLogisticsSiteId())) {
                throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                        "运单 " + waybill.getWaybillNo() + " 的收件地址不属于你的网点");
            }
        } else if (Integer.valueOf(BIZ_STATUS_RETURNING).equals(waybill.getBizStatus())) {
            if (!Integer.valueOf(STATUS_INBOUND).equals(waybill.getStatus())) {
                throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                        "运单 " + waybill.getWaybillNo() + " 当前状态不能派送");
            }
            Optional<String> coveringSiteId = routingMapper
                    .findCoveringSiteId(waybill.getSenderAdcode());
            if (coveringSiteId.isEmpty()
                    || !coveringSiteId.get().equals(staff.getLogisticsSiteId())) {
                throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                        "运单 " + waybill.getWaybillNo() + " 的寄件地址不属于你的网点");
            }
        } else {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单 " + waybill.getWaybillNo() + " 已取消、异常或待取消，不能派送");
        }
    }

    private static boolean isForward(WaybillRow waybill) {
        return waybill.getBizStatus() == null
                || waybill.getBizStatus() == BIZ_STATUS_NORMAL;
    }

    /** 异常或待取消票不参与派送，直接标记跳过；重复标记失败不影响其他票。 */
    private void markSkippedQuietly(String waybillId) {
        deliveryTaskMapper.findActiveItem(waybillId).ifPresent(item -> {
            try {
                deliveryTaskGuard.markSkipped(item);
            } catch (RuntimeException e) {
                log.warn("派送任务标记异常票跳过失败 waybillId={}: {}", waybillId, e.getMessage());
            }
        });
    }

    private boolean isBlockedByExceptionOrCancel(WaybillRow waybill) {
        int exceptionStatus = waybill.getExceptionStatus() == null
                ? 0 : waybill.getExceptionStatus();
        return exceptionStatus != 0
                || waybillCancelMapper.countPending(waybill.getWaybillId()) > 0;
    }

    private void sendReceiverCodes(List<WaybillRow> waybills) {
        List<WaybillRow> prepaid = waybills.stream()
                .filter(DeliveryTaskStaffService::isForward)
                .filter(row -> Integer.valueOf(PAY_METHOD_PREPAID).equals(row.getPayMethod()))
                .filter(row -> row.getReceiverCode() != null && !row.getReceiverCode().isBlank())
                .toList();
        if (prepaid.isEmpty()) {
            return;
        }
        Runnable send = () -> prepaid.forEach(row -> smsClient.sendReceiverCode(
                row.getReceiverPhone(), row.getWaybillNo(), row.getReceiverCode(),
                row.getWaybillId()));
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send.run();
                }
            });
        } else {
            send.run();
        }
    }

    private List<DeliveryTaskVO.Item> listItems(String deliveryTaskId) {
        return deliveryTaskMapper.listItems(deliveryTaskId).stream()
                .map(row -> new DeliveryTaskVO.Item(
                        row.getWaybillId(), row.getWaybillNo(), row.getSortNo(),
                        DeliveryTaskService.itemTypeOf(row.getBizStatus()),
                        row.getReceiverName(), row.getReceiverPhone(), row.getReceiverAddress(),
                        row.getItemName(), row.getItemWeight(), row.getPayMethod(),
                        row.getRequiresReceiverCode(), row.getResult(),
                        DeliveryTaskService.resultName(row.getResult()), row.getFinishedAt()))
                .toList();
    }

    private StaffRow requireCourier(String accountId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        SiteOptionRow site = siteMapper.findById(staff.getLogisticsSiteId())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持派送");
        }
        return staff;
    }
}
