package me.feseis.fish.logistics.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.HandoverItemRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.routing.RouteResolver;
import me.feseis.fish.logistics.routing.RoutingSnapshot;
import me.feseis.fish.logistics.support.HandoverResourceRule;
import me.feseis.fish.logistics.vo.workbench.HandoverResourcesRespVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateRespVO;
import me.feseis.fish.logistics.vo.staff.SiteOptionVO;
import me.feseis.fish.logistics.vo.workbench.SiteStoredWaybillsRespVO;
import org.springframework.stereotype.Service;

/**
 * 网点工作台查询：暂存运单、可选司机车辆、批量封单建车。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteWorkbenchService {

    private static final int STAFF_ROLE_DRIVER = 3;
    private static final int DIRECTION_FORWARD = 1;
    private static final int DIRECTION_RETURN = 2;

    private final SiteMapper siteMapper;
    private final WaybillMapper waybillMapper;
    private final HandoverMapper handoverMapper;
    private final StaffMapper staffMapper;
    private final VehicleMapper vehicleMapper;
    private final RouteResolver routeResolver;
    private final SiteHandoverTxService siteHandoverTxService;
    private final HandoverResourceRule resourceRule;

    /** 网点选择列表，供管理端与内部工具共用；不过滤启用状态与类型。 */
    public List<SiteOptionVO> sites() {
        return siteMapper.listAll().stream()
                .map(row -> new SiteOptionVO(row.getSiteId(), row.getSiteCode(), row.getSiteName(),
                        row.getSiteType(), row.getEnabled()))
                .toList();
    }

    public SiteStoredWaybillsRespVO storedWaybills(String siteCode) {
        SiteOptionRow site = siteMapper.findByCode(siteCode)
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        RoutingSnapshot snapshot = routeResolver.loadSnapshot();
        Map<String, SiteOptionRow> siteCache = new HashMap<>();
        siteCache.put(site.getSiteId(), site);

        Map<String, GroupBuilder> groups = new LinkedHashMap<>();
        List<SiteStoredWaybillsRespVO.Unrouted> unrouted = new ArrayList<>();
        for (WaybillRow waybill : waybillMapper.listInboundBySite(site.getSiteId())) {
            Optional<TransportLineRow> next = routeResolver
                    .next(snapshot, waybill.getCurrentSiteId(), waybill.getReceiverAdcode());
            if (next.isEmpty()) {
                unrouted.add(toUnrouted(waybill));
                continue;
            }
            TransportLineRow line = next.get();
            SiteOptionRow toSite = siteCache.computeIfAbsent(line.getDestSiteId(),
                    id -> siteMapper.findById(id).orElse(null));
            HandoverItemRow active = handoverMapper.findActiveItem(waybill.getWaybillId())
                    .orElse(null);
            GroupBuilder group = groups.computeIfAbsent(DIRECTION_FORWARD + ":" + line.getTransportLineId(),
                    key -> new GroupBuilder(line, DIRECTION_FORWARD, toSite,
                            resourceRule.candidateSiteIds(line)));
            group.waybills.add(toWaybill(waybill, active));
        }

        for (WaybillRow waybill : waybillMapper.listReturningBySite(site.getSiteId())) {
            Optional<TransportLineRow> next = routeResolver
                    .next(snapshot, waybill.getCurrentSiteId(), waybill.getSenderAdcode());
            if (next.isEmpty()) {
                unrouted.add(toUnrouted(waybill));
                continue;
            }
            TransportLineRow line = next.get();
            SiteOptionRow toSite = siteCache.computeIfAbsent(line.getDestSiteId(),
                    id -> siteMapper.findById(id).orElse(null));
            HandoverItemRow active = handoverMapper.findActiveItem(waybill.getWaybillId())
                    .orElse(null);
            GroupBuilder group = groups.computeIfAbsent(DIRECTION_RETURN + ":" + line.getTransportLineId(),
                    key -> new GroupBuilder(line, DIRECTION_RETURN, toSite,
                            resourceRule.candidateSiteIds(line)));
            group.waybills.add(toWaybill(waybill, active));
        }

        List<SiteStoredWaybillsRespVO.Waybill> deliveryWaybills = waybillMapper
                .listDeliveryBySite(site.getSiteId()).stream()
                .map(row -> toWaybill(row, null))
                .toList();
        List<SiteStoredWaybillsRespVO.Waybill> returnSignWaybills = waybillMapper
                .listReturnSignBySite(site.getSiteId()).stream()
                .map(row -> toWaybill(row, null))
                .toList();

        return new SiteStoredWaybillsRespVO(
                site.getSiteCode(),
                site.getSiteName(),
                groups.values().stream().map(GroupBuilder::build).toList(),
                deliveryWaybills,
                returnSignWaybills,
                unrouted);
    }

    private static SiteStoredWaybillsRespVO.Unrouted toUnrouted(WaybillRow waybill) {
        return new SiteStoredWaybillsRespVO.Unrouted(
                waybill.getWaybillId(), waybill.getWaybillNo(),
                waybill.getSenderName(), waybill.getCreatedAt());
    }

    private static SiteStoredWaybillsRespVO.Waybill toWaybill(WaybillRow waybill,
                                                              HandoverItemRow active) {
        return new SiteStoredWaybillsRespVO.Waybill(
                waybill.getWaybillId(),
                waybill.getWaybillNo(),
                waybill.getSenderName(),
                waybill.getSenderCity(),
                waybill.getSenderDistrict(),
                waybill.getSenderDetailAddr(),
                waybill.getReceiverCity(),
                waybill.getReceiverDistrict(),
                waybill.getItemName(),
                waybill.getItemWeight(),
                waybill.getCreatedAt(),
                active == null ? null : active.getHandoverId(),
                active == null ? null : active.getHandoverNo(),
                active == null ? null : active.getLoadedAt());
    }

    public HandoverResourcesRespVO resources() {
        List<HandoverResourcesRespVO.Driver> drivers = staffMapper
                .listOnDutyByRole(STAFF_ROLE_DRIVER).stream()
                .map(row -> new HandoverResourcesRespVO.Driver(
                        row.getStaffId(), row.getStaffName(), row.getStaffPhone(),
                        row.getSiteId(), row.getSiteCode(), row.getSiteName(),
                        row.getCurrentSiteId(), row.getCurrentSiteCode(), row.getCurrentSiteName()))
                .toList();
        List<HandoverResourcesRespVO.Vehicle> vehicles = vehicleMapper
                .listAvailable().stream()
                .map(row -> new HandoverResourcesRespVO.Vehicle(
                        row.getVehicleId(), row.getPlateNo(), row.getVehicleType(),
                        row.getLoadWeight(), row.getSiteId(), row.getSiteCode(), row.getSiteName(),
                        row.getCurrentSiteId(), row.getCurrentSiteCode(), row.getCurrentSiteName()))
                .toList();
        return new HandoverResourcesRespVO(drivers, vehicles);
    }

    public SiteHandoverCreateRespVO createHandovers(String siteCode,
                                                     SiteHandoverCreateReqVO req) {
        SiteOptionRow site = siteMapper.findByCode(siteCode)
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));

        Set<String> lineIds = new HashSet<>();
        for (SiteHandoverCreateReqVO.Assignment assignment : req.assignments()) {
            int direction = assignment.direction() == null ? 1 : assignment.direction();
            if (!lineIds.add(direction + ":" + assignment.transportLineId())) {
                throw BizException.of(ErrorCode.INVALID_PARAM, "同一线路同一方向只能提交一次");
            }
        }

        List<SiteHandoverCreateRespVO.Result> results = new ArrayList<>();
        for (SiteHandoverCreateReqVO.Assignment assignment : req.assignments()) {
            try {
                results.add(siteHandoverTxService.createOne(site, assignment));
            } catch (BizException e) {
                results.add(new SiteHandoverCreateRespVO.Result(
                        assignment.transportLineId(), null, null, null, 0,
                        false, e.getMessage()));
            } catch (RuntimeException e) {
                log.warn("批量建单失败 lineId={} direction={}", assignment.transportLineId(),
                        assignment.direction(), e);
                results.add(new SiteHandoverCreateRespVO.Result(
                        assignment.transportLineId(), null, null, null, 0,
                        false, "建单失败"));
            }
        }
        return new SiteHandoverCreateRespVO(site.getSiteCode(), results);
    }

    private static final class GroupBuilder {
        private final TransportLineRow line;
        private final int direction;
        private final SiteOptionRow toSite;
        private final List<String> resourceSiteIds;
        private final List<SiteStoredWaybillsRespVO.Waybill> waybills = new ArrayList<>();

        private GroupBuilder(TransportLineRow line, int direction, SiteOptionRow toSite,
                             List<String> resourceSiteIds) {
            this.line = line;
            this.direction = direction;
            this.toSite = toSite;
            this.resourceSiteIds = resourceSiteIds;
        }

        private SiteStoredWaybillsRespVO.Group build() {
            return new SiteStoredWaybillsRespVO.Group(
                    line.getTransportLineId(),
                    line.getLineCode(),
                    direction,
                    line.getDestSiteId(),
                    toSite == null ? null : toSite.getSiteCode(),
                    toSite == null ? null : toSite.getSiteName(),
                    resourceSiteIds,
                    List.copyOf(waybills));
        }
    }
}
