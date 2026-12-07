package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.LogisticsSmsClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.DeliveryTaskMapper;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskListRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 员工端派送任务：列表、详情、开始与结束。开始派送逐票迁移状态并给寄付票发收件码。
 */
@Service
@RequiredArgsConstructor
public class DeliveryTaskStaffService {

    private static final int STAFF_ROLE_COURIER = 1;
    private static final int SITE_TYPE_BUSINESS = 1;
    private static final int STATUS_INBOUND = 10;
    private static final int STATUS_DELIVERING = 4;
    private static final int TASK_PENDING = 0;
    private static final int TASK_DELIVERING = 1;
    private static final int PAY_METHOD_PREPAID = 1;
    private static final int BIZ_STATUS_NORMAL = 0;
    private static final int BIZ_STATUS_RETURNING = 2;

    private final DeliveryTaskMapper deliveryTaskMapper;
    private final StaffGuard staffGuard;
    private final SiteMapper siteMapper;
    private final RoutingMapper routingMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final WaybillLifecycleService waybillLifecycleService;
    private final LogisticsSmsClient smsClient;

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
        for (WaybillRow waybill : waybills) {
            requireDeliverable(waybill, staff);
        }
        for (WaybillRow waybill : waybills) {
            if (isForward(waybill)
                    && Integer.valueOf(STATUS_INBOUND).equals(waybill.getStatus())) {
                waybillLifecycleService.startForDeliveryTask(waybill, staff);
            }
        }
        if (deliveryTaskMapper.markStarted(deliveryTaskId, LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "任务状态已变更，请刷新后重试");
        }
        sendReceiverCodes(waybills);
        return detail(accountId, deliveryTaskId);
    }

    /** 任务 1→2；所有票已处理（结果非空或运单异常）才允许结束。 */
    @Transactional
    public DeliveryTaskVO finish(String accountId, String deliveryTaskId) {
        StaffRow staff = requireCourier(accountId);
        DeliveryTaskRow task = deliveryTaskMapper.findByIdForUpdate(deliveryTaskId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        if (!staff.getLogisticsStaffId().equals(task.getCourierStaffId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "该派送任务不属于你");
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
