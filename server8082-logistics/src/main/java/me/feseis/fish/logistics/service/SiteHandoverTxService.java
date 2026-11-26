package me.feseis.fish.logistics.service;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffOptionRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import me.feseis.fish.logistics.mapper.model.VehicleOptionRow;
import me.feseis.fish.logistics.support.HandoverResourceGuard;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 网点工作台单条线路建单事务：校验资源后生成待发交接单，失败不影响其他线路。
 */
@Service
@RequiredArgsConstructor
public class SiteHandoverTxService {

    private final RoutingMapper routingMapper;
    private final HandoverMapper handoverMapper;
    private final HandoverManifestService handoverManifestService;
    private final HandoverResourceGuard resourceGuard;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SiteHandoverCreateRespVO.Result createOne(SiteOptionRow site,
                                                     SiteHandoverCreateReqVO.Assignment assignment) {
        TransportLineRow line = routingMapper.findEnabledLineById(assignment.transportLineId())
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运输线路不存在或已停用"));
        if (!site.getSiteId().equals(line.getOriginSiteId())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "线路起点不是该网点");
        }

        StaffOptionRow driver = resourceGuard.requireDriver(line, assignment.driverStaffId());
        VehicleOptionRow vehicle = resourceGuard.requireVehicle(line, assignment.vehicleId());

        int direction = assignment.direction() == null ? 1 : assignment.direction();
        if (direction != 1 && direction != 2) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "交接方向只能是 1 或 2");
        }

        String handoverId = handoverManifestService.create(
                line, vehicle.getVehicleId(), driver.getStaffId(),
                driver.getStaffName(), site.getSiteName(), direction);
        HandoverRow handover = handoverMapper.findById(handoverId)
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        int waybillCount = handoverMapper.listItems(handoverId).size();

        return new SiteHandoverCreateRespVO.Result(
                line.getTransportLineId(),
                line.getLineCode(),
                handoverId,
                handover.getHandoverNo(),
                waybillCount,
                true,
                null);
    }
}
