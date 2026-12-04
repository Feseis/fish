package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.support.HandoverResourceGuard;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.support.WaybillStatusGuard;
import me.feseis.fish.logistics.vo.handover.HandoverCreateReqVO;
import me.feseis.fish.logistics.vo.handover.HandoverLoadReqVO;
import me.feseis.fish.logistics.vo.handover.HandoverRespVO;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.HandoverItemRow;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.StaffOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 交接单（班次）：创建待发 → 分批扫码装车 → 发车 → 到达。
 * 装车时按路由解析校验「这票货是否该上这条线路」，调用方不选线路。
 */
@Service
@RequiredArgsConstructor
public class HandoverService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_DEPARTED = 1;
    private static final int STATUS_ARRIVED = 2;

    private static final int WAYBILL_INBOUND = 10;
    private static final int WAYBILL_IN_TRANSIT = 3;

    private static final int OP_STAFF = 2;
    private static final int TRACE_ARRIVE = 2;
    private static final int TRACE_LEAVE = 3;

    private static final int STAFF_ROLE_DRIVER = 3;

    private final HandoverMapper handoverMapper;
    private final WaybillMapper waybillMapper;
    private final RoutingMapper routingMapper;
    private final StaffMapper staffMapper;
    private final VehicleMapper vehicleMapper;
    private final HandoverManifestService handoverManifestService;
    private final HandoverResourceGuard resourceGuard;
    private final WaybillTraceService traceService;
    private final WaybillStatusGuard statusGuard;
    private final StaffGuard staffGuard;
    private final WaybillStateMachine stateMachine;

    @Transactional
    public HandoverRespVO create(String accountId, HandoverCreateReqVO req) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        TransportLineRow line = routingMapper.findEnabledLineById(req.transportLineId())
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运输线路不存在或已停用"));
        if (req.driverStaffId() == null || req.driverStaffId().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "必须指定司机");
        }
        StaffOptionRow driver = resourceGuard.requireDriver(line, req.driverStaffId());
        if (req.vehicleId() == null || req.vehicleId().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "必须指定车辆");
        }
        resourceGuard.requireVehicle(line, req.vehicleId());

        String handoverId = handoverManifestService.create(
                line, req.vehicleId(), driver.getStaffId(), driver.getStaffName(),
                staff.getStaffName());
        return detail(handoverId);
    }

    @Transactional
    public HandoverRespVO load(String accountId, String handoverId, HandoverLoadReqVO req) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        if (!Integer.valueOf(STAFF_ROLE_DRIVER).equals(staff.getStaffRole())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "需要司机岗位才能装车");
        }
        HandoverRow handover = handoverMapper.findByIdForUpdate(handoverId)
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        if (!handover.getFromSiteId().equals(staff.getLogisticsSiteId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "司机不属于交出网点");
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(handover.getStatus())) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID, "交接单已发车或已到达");
        }

        WaybillRow waybill = waybillMapper.findByNoForUpdate(req.waybillNo().trim())
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        HandoverItemRow item = handoverMapper.findItem(handoverId, waybill.getWaybillId())
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单 " + waybill.getWaybillNo() + " 不在本单清单"));
        if (item.getLoadedAt() != null) {
            return detail(handoverId);
        }

        statusGuard.require(waybill.getStatus(), WAYBILL_INBOUND);
        if (!handover.getFromSiteId().equals(waybill.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                    "运单 " + waybill.getWaybillNo() + " 不在交出网点");
        }
        requireDirectionMatches(handover, waybill);

        LocalDateTime now = LocalDateTime.now();
        if (handoverMapper.markItemLoaded(handoverId, waybill.getWaybillId(), now) != 1) {
            return detail(handoverId);
        }
        WaybillState to = stateMachine.fire(waybill, WaybillEvent.LOAD);
        traceService.write(waybill.getWaybillId(), OP_STAFF, staff.getLogisticsStaffId(),
                staff.getStaffName(), TRACE_LEAVE, to.status(),
                handover.getFromSiteId(), now);

        return detail(handoverId);
    }

    /** 发车、到达只能由本单指定司机操作。 */
    private static void requireAssignedDriver(HandoverRow handover, StaffRow staff) {
        if (handover.getDriverStaffId() == null
                || !handover.getDriverStaffId().equals(staff.getLogisticsStaffId())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "仅本单司机可操作");
        }
    }

    /** 正向交接单只装正常运单，退回交接单只装退回中运单。 */
    private static void requireDirectionMatches(HandoverRow handover, WaybillRow waybill) {
        int direction = handover.getDirection() == null ? 1 : handover.getDirection();
        int bizStatus = WaybillState.of(waybill).bizStatus();
        if (direction == 1 && bizStatus != 0) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "正向交接单只能装正常运单");
        }
        if (direction == 2 && bizStatus != 2) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "退回交接单只能装退回中运单");
        }
    }

    @Transactional
    public HandoverRespVO depart(String accountId, String handoverId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        HandoverRow handover = handoverMapper.findByIdForUpdate(handoverId)
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        requireAssignedDriver(handover, staff);
        if (handover.getDriverStaffId() != null) {
            staffMapper.findOnDutyById(handover.getDriverStaffId())
                    .orElseThrow(() -> BizException.of(ErrorCode.STAFF_FORBIDDEN, "司机已离职，无法发车"));
        }
        if (handover.getVehicleId() != null) {
            vehicleMapper.findAvailableById(handover.getVehicleId())
                    .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "车辆不存在或不可用，无法发车"));
        }
        if (handoverMapper.listItemWaybillIds(handoverId).isEmpty()) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID, "交接单没有清单");
        }
        int unloaded = handoverMapper.countUnloadedItems(handoverId);
        if (unloaded > 0) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID,
                    "还有 " + unloaded + " 票未装车");
        }
        int updated = handoverMapper.markDeparted(handoverId, LocalDateTime.now());
        if (updated != 1) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID, "交接单当前状态不允许发车");
        }
        return detail(handoverId);
    }

    @Transactional
    public HandoverRespVO arrive(String accountId, String handoverId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        HandoverRow handover = handoverMapper.findByIdForUpdate(handoverId)
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        requireAssignedDriver(handover, staff);
        if (Integer.valueOf(STATUS_ARRIVED).equals(handover.getStatus())) {
            return detail(handoverId);
        }
        if (!Integer.valueOf(STATUS_DEPARTED).equals(handover.getStatus())) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID, "交接单当前状态不允许到达");
        }
        int updated = handoverMapper.markArrived(handoverId, LocalDateTime.now());
        if (updated != 1) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID, "交接单当前状态不允许到达");
        }
        if (handover.getVehicleId() != null) {
            vehicleMapper.updateCurrentSite(handover.getVehicleId(), handover.getToSiteId());
        }
        // 到达后司机当前网点必须落到目的网点；更新失败说明人员记录已失效。
        if (staffMapper.updateCurrentSite(handover.getDriverStaffId(), handover.getToSiteId()) != 1) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "司机不存在，无法登记到达网点");
        }

        LocalDateTime now = LocalDateTime.now();
        for (String waybillId : handoverMapper.listItemWaybillIds(handoverId)) {
            WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
            if (!Integer.valueOf(WAYBILL_IN_TRANSIT).equals(waybill.getStatus())) {
                continue;
            }
            waybillMapper.updateCurrentSite(waybillId, handover.getToSiteId());
            traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                    TRACE_ARRIVE, WAYBILL_IN_TRANSIT, handover.getToSiteId(), now);
        }

        return detail(handoverId);
    }

    @Transactional(readOnly = true)
    public HandoverRespVO detail(String handoverId) {
        HandoverRow handover = handoverMapper.findById(handoverId)
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        List<HandoverRespVO.Item> items = handoverMapper.listItems(handoverId).stream()
                .map(item -> new HandoverRespVO.Item(
                        item.getWaybillId(), item.getWaybillNo(), item.getLoadedAt()))
                .toList();
        return toResponse(handover, items);
    }

    private static HandoverRespVO toResponse(HandoverRow row, List<HandoverRespVO.Item> items) {
        return new HandoverRespVO(
                row.getHandoverId(),
                row.getHandoverNo(),
                row.getTransportLineId(),
                row.getDirection(),
                row.getFromSiteId(),
                row.getToSiteId(),
                row.getVehiclePlate(),
                row.getDriverName(),
                row.getDepartedAt(),
                row.getArrivedAt(),
                row.getStatus(),
                items);
    }
}
