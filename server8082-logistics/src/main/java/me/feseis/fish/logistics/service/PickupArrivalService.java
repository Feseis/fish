package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.config.properties.PickupProperties;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillOperationRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPickupVerifyReqVO;
import org.springframework.stereotype.Service;

/**
 * 揽收编排：先提交揽收事务，再按揽收网点自动执行一次到达入站。
 * 演示时跳过装车、发车与运输；入站失败只记录日志，不影响揽收结果，失败票可由系统工具补录。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PickupArrivalService {

    private final WaybillLifecycleService waybillLifecycleService;
    private final WaybillMapper waybillMapper;
    private final SiteMapper siteMapper;
    private final WaybillInboundService waybillInboundService;
    private final PickupProperties properties;

    public WaybillOperationRespVO verifyPickup(String accountId, String waybillId,
                                               WaybillPickupVerifyReqVO req) {
        WaybillOperationRespVO response = waybillLifecycleService.verifyPickup(
                accountId, waybillId, req);
        Integer status = autoInboundIfEnabled(response.waybillId(), response.waybillNo());
        return status == null ? response
                : new WaybillOperationRespVO(response.waybillId(), response.waybillNo(), status);
    }

    /** 开关开启时执行一次到达入站；返回入站后状态，关闭或失败返回 null。 */
    public Integer autoInboundIfEnabled(String waybillId, String waybillNo) {
        if (!properties.autoInboundOnPickupEnabled()) {
            return null;
        }
        return autoInbound(waybillId, waybillNo);
    }

    private Integer autoInbound(String waybillId, String waybillNo) {
        try {
            WaybillRow waybill = waybillMapper.findById(waybillId).orElse(null);
            if (waybill == null || waybill.getCurrentSiteId() == null) {
                return null;
            }
            SiteOptionRow site = siteMapper.findById(waybill.getCurrentSiteId()).orElse(null);
            if (site == null) {
                log.warn("揽收自动到达跳过：网点不存在 waybillNo={} siteId={}",
                        waybillNo, waybill.getCurrentSiteId());
                return null;
            }
            WaybillInboundRespVO result = waybillInboundService.inbound(
                    new WaybillInboundReqVO(site.getSiteCode(), LocalDateTime.now(),
                            List.of(waybillNo)));
            if (!result.rejected().isEmpty() || result.accepted().isEmpty()) {
                log.warn("揽收自动到达失败 waybillNo={} site={} rejected={}",
                        waybillNo, site.getSiteCode(), result.rejected());
                return null;
            }
            Integer status = result.accepted().get(0).status();
            log.info("揽收自动到达完成 waybillNo={} site={} status={}",
                    waybillNo, site.getSiteCode(), status);
            return status;
        } catch (RuntimeException e) {
            log.warn("揽收自动到达异常 waybillNo={}", waybillNo, e);
            return null;
        }
    }
}
