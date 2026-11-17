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
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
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
    private static final int STATUS_PENDING = 0;
    private static final int WAYBILL_INBOUND = 10;

    private final HandoverMapper handoverMapper;
    private final WaybillMapper waybillMapper;
    private final RouteResolver routeResolver;
    private final HandoverNoGenerator handoverNoGenerator;

    @Transactional
    public String create(TransportLineRow line,
                         String vehicleId,
                         String driverStaffId,
                         String driverName,
                         String operatorName) {
        List<String> manifest = buildManifest(line);
        if (manifest.isEmpty()) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID,
                    "本站没有该线路的待装车运单");
        }

        HandoverRow row = new HandoverRow();
        row.setHandoverId(UUID.randomUUID().toString());
        row.setHandoverNo(handoverNoGenerator.next());
        row.setTransportLineId(line.getTransportLineId());
        row.setDirection(DIRECTION_FORWARD);
        row.setFromSiteId(line.getOriginSiteId());
        row.setToSiteId(line.getDestSiteId());
        row.setVehicleId(vehicleId);
        row.setVehiclePlate(null);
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

    private List<String> buildManifest(TransportLineRow line) {
        List<WaybillRow> candidates = waybillMapper.listInboundBySite(line.getOriginSiteId());
        RoutingSnapshot snapshot = routeResolver.loadSnapshot();
        List<String> manifest = new ArrayList<>();
        for (WaybillRow candidate : candidates) {
            Optional<TransportLineRow> next = routeResolver
                    .next(snapshot, candidate.getCurrentSiteId(), candidate.getReceiverAdcode());
            if (next.isEmpty()
                    || !next.get().getTransportLineId().equals(line.getTransportLineId())) {
                continue;
            }
            WaybillRow locked = waybillMapper.findByIdForUpdate(candidate.getWaybillId())
                    .orElse(null);
            if (locked == null
                    || !Integer.valueOf(WAYBILL_INBOUND).equals(locked.getStatus())
                    || !line.getOriginSiteId().equals(locked.getCurrentSiteId())) {
                continue;
            }
            if (handoverMapper.countActiveItem(candidate.getWaybillId()) > 0) {
                continue;
            }
            manifest.add(candidate.getWaybillId());
        }
        return manifest;
    }
}
