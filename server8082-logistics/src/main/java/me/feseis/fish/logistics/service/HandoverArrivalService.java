package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.config.properties.HandoverProperties;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.model.HandoverItemRow;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.vo.handover.HandoverRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import org.springframework.stereotype.Service;

/**
 * 到达编排：先提交到达事务，再按交接单清单自动入站。
 * 入站失败只记录日志，不影响到达结果，失败票可由系统工具补录。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HandoverArrivalService {

    private static final int STATUS_ARRIVED = 2;
    private static final int MAX_BATCH = 100;

    private final HandoverService handoverService;
    private final HandoverMapper handoverMapper;
    private final SiteMapper siteMapper;
    private final StaffMapper staffMapper;
    private final VehicleMapper vehicleMapper;
    private final WaybillInboundService waybillInboundService;
    private final HandoverProperties properties;

    public HandoverRespVO arrive(String accountId, String handoverId) {
        HandoverRespVO response = handoverService.arrive(accountId, handoverId);
        if (properties.autoInboundOnArriveEnabled()) {
            autoInbound(handoverId);
        }
        if (properties.autoResetResourcesOnArriveEnabled()) {
            autoResetResources(handoverId);
        }
        return response;
    }

    private void autoResetResources(String handoverId) {
        try {
            HandoverRow handover = handoverMapper.findById(handoverId).orElse(null);
            if (handover == null || !Integer.valueOf(STATUS_ARRIVED).equals(handover.getStatus())) {
                return;
            }
            if (handover.getDriverStaffId() != null
                    && staffMapper.resetCurrentSiteIfIdle(handover.getDriverStaffId()) == 1) {
                log.info("到达自动复位司机 handover={} driver={}",
                        handover.getHandoverNo(), handover.getDriverStaffId());
            }
            if (handover.getVehicleId() != null
                    && vehicleMapper.resetCurrentSiteIfIdle(handover.getVehicleId()) == 1) {
                log.info("到达自动复位车辆 handover={} vehicle={}",
                        handover.getHandoverNo(), handover.getVehicleId());
            }
        } catch (RuntimeException e) {
            log.warn("到达自动复位资源失败 handoverId={}: {}", handoverId, e.getMessage());
        }
    }

    private void autoInbound(String handoverId) {
        try {
            HandoverRow handover = handoverMapper.findById(handoverId).orElse(null);
            if (handover == null || !Integer.valueOf(STATUS_ARRIVED).equals(handover.getStatus())) {
                return;
            }
            SiteOptionRow site = siteMapper.findById(handover.getToSiteId()).orElse(null);
            if (site == null) {
                log.warn("到达自动入站跳过：目的网点不存在 handover={} toSiteId={}",
                        handover.getHandoverNo(), handover.getToSiteId());
                return;
            }
            List<String> waybillNos = handoverMapper.listItems(handoverId).stream()
                    .filter(item -> item.getLoadedAt() != null)
                    .map(HandoverItemRow::getWaybillNo)
                    .toList();
            if (waybillNos.isEmpty()) {
                return;
            }
            LocalDateTime occurredAt = handover.getArrivedAt() == null
                    ? LocalDateTime.now() : handover.getArrivedAt();
            for (int start = 0; start < waybillNos.size(); start += MAX_BATCH) {
                List<String> batch = waybillNos.subList(start,
                        Math.min(start + MAX_BATCH, waybillNos.size()));
                inboundBatch(handover, site, batch, occurredAt);
            }
        } catch (RuntimeException e) {
            log.warn("到达自动入站失败 handoverId={}: {}", handoverId, e.getMessage());
        }
    }

    private void inboundBatch(HandoverRow handover, SiteOptionRow site,
                              List<String> waybillNos, LocalDateTime occurredAt) {
        try {
            WaybillInboundRespVO result = waybillInboundService.inbound(
                    new WaybillInboundReqVO(site.getSiteCode(), occurredAt, waybillNos));
            if (result.rejected().isEmpty()) {
                log.info("到达自动入站完成 handover={} site={} accepted={}",
                        handover.getHandoverNo(), site.getSiteCode(), result.accepted().size());
            } else {
                log.warn("到达自动入站部分失败 handover={} site={} rejected={}",
                        handover.getHandoverNo(), site.getSiteCode(), result.rejected());
            }
        } catch (RuntimeException e) {
            log.warn("到达自动入站批次失败 handover={} site={}: {}",
                    handover.getHandoverNo(), site.getSiteCode(), e.getMessage());
        }
    }
}
