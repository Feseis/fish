package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import me.feseis.fish.logistics.mapper.model.VehicleOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.routing.RouteResolver;
import me.feseis.fish.logistics.routing.RoutingSnapshot;
import me.feseis.fish.logistics.support.HandoverNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 交接单建单与封单：冻结本站该线路所有已入站、未被其他未完成交接单占用的运单。
 * 员工接口与网点工作台共用，调用方只负责身份校验与参数选择。
 */
@Service
@RequiredArgsConstructor
public class HandoverManifestService {

    private static final int DIRECTION_FORWARD = 1;
    private static final int DIRECTION_RETURN = 2;
    private static final int STATUS_PENDING = 0;
    private static final int WAYBILL_INBOUND = 10;
    private static final int BIZ_NORMAL = 0;
    private static final int BIZ_RETURNING = 2;
    private static final int EXCEPTION_NONE = 0;

    private final HandoverMapper handoverMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final VehicleMapper vehicleMapper;
    private final RouteResolver routeResolver;
    private final HandoverNoGenerator handoverNoGenerator;

    /** 正向交接单。 */
    @Transactional
    public String create(TransportLineRow line,
                         String vehicleId,
                         String driverStaffId,
                         String driverName,
                         String operatorName) {
        return create(line, vehicleId, driverStaffId, driverName, operatorName, DIRECTION_FORWARD);
    }

    @Transactional
    public String create(TransportLineRow line,
                         String vehicleId,
                         String driverStaffId,
                         String driverName,
                         String operatorName,
                         int direction) {
        if (driverStaffId == null || driverStaffId.isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "必须指定司机");
        }
        if (vehicleId == null || vehicleId.isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "必须指定车辆");
        }
        List<String> manifest = buildManifest(line, direction);
        if (manifest.isEmpty()) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID,
                    "本站没有该线路的待装车运单");
        }

        HandoverRow row = new HandoverRow();
        row.setHandoverId(UUID.randomUUID().toString());
        row.setHandoverNo(handoverNoGenerator.next());
        row.setTransportLineId(line.getTransportLineId());
        row.setDirection(direction);
        row.setFromSiteId(line.getOriginSiteId());
        row.setToSiteId(line.getDestSiteId());
        row.setVehicleId(vehicleId);
        // 车牌快照：建单时固化，避免车辆改牌后历史交接单追溯失真
        row.setVehiclePlate(vehicleMapper.findAvailableById(vehicleId)
                .map(VehicleOptionRow::getPlateNo)
                .orElse(null));
        row.setDriverStaffId(driverStaffId);
        row.setDriverName(driverName);
        row.setOperatorName(operatorName);
        row.setDepartedAt(null);
        row.setArrivedAt(null);
        row.setStatus(STATUS_PENDING);
        handoverMapper.insert(row);

        for (String waybillId : manifest) {
            handoverMapper.insertItem(
                    UUID.randomUUID().toString(), row.getHandoverId(), waybillId, null);
        }
        return row.getHandoverId();
    }

    /**
     * 正向按收件 adcode、装正常运单；退回按寄件 adcode、装退回中运单。
     */
    private List<String> buildManifest(TransportLineRow line, int direction) {
        boolean returning = direction == DIRECTION_RETURN;
        List<WaybillRow> candidates = returning
                ? waybillMapper.listReturningBySite(line.getOriginSiteId())
                : waybillMapper.listInboundBySite(line.getOriginSiteId());
        int expectedBiz = returning ? BIZ_RETURNING : BIZ_NORMAL;
        RoutingSnapshot snapshot = routeResolver.loadSnapshot();
        List<String> manifest = new ArrayList<>();
        for (WaybillRow candidate : candidates) {
            String destAdcode = returning ? candidate.getSenderAdcode() : candidate.getReceiverAdcode();
            Optional<TransportLineRow> next = routeResolver
                    .next(snapshot, candidate.getCurrentSiteId(), destAdcode);
            if (next.isEmpty()
                    || !next.get().getTransportLineId().equals(line.getTransportLineId())) {
                continue;
            }
            WaybillRow locked = waybillMapper.findByIdForUpdate(candidate.getWaybillId())
                    .orElse(null);
            if (locked == null
                    || !Integer.valueOf(WAYBILL_INBOUND).equals(locked.getStatus())
                    || !line.getOriginSiteId().equals(locked.getCurrentSiteId())
                    || !Integer.valueOf(expectedBiz).equals(locked.getBizStatus())
                    || !Integer.valueOf(EXCEPTION_NONE).equals(locked.getExceptionStatus())) {
                continue;
            }
            // 锁内复核，均为当前读：待生效取消、已被其他未完成交接单占用。
            if (waybillCancelMapper.findPendingForUpdate(candidate.getWaybillId()).isPresent()) {
                continue;
            }
            if (handoverMapper.findActiveItemForUpdate(candidate.getWaybillId()).isPresent()) {
                continue;
            }
            manifest.add(candidate.getWaybillId());
        }
        return manifest;
    }
}
