package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillSiteRespVO;
import org.springframework.stereotype.Service;

/**
 * 网点机器入站：批量调度逐票事务，并给入站脚本提供当前网点查询。
 */
@Service
@RequiredArgsConstructor
public class WaybillInboundService {

    private final SiteMapper siteMapper;
    private final WaybillMapper waybillMapper;
    private final HandoverMapper handoverMapper;
    private final WaybillInboundTxService inboundTxService;

    public WaybillInboundRespVO inbound(WaybillInboundReqVO req) {
        SiteOptionRow site = siteMapper.findByCode(req.siteCode().trim())
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
        LocalDateTime occurredAt = req.occurredAt() == null
                ? LocalDateTime.now() : req.occurredAt();

        Set<String> distinctNos = new LinkedHashSet<>();
        for (String waybillNo : req.waybillNos()) {
            if (waybillNo != null && !waybillNo.isBlank()) {
                distinctNos.add(waybillNo.trim());
            }
        }

        List<WaybillInboundRespVO.Accepted> accepted = new ArrayList<>();
        List<WaybillInboundRespVO.Rejected> rejected = new ArrayList<>();
        for (String waybillNo : distinctNos) {
            try {
                accepted.add(inboundTxService.inboundOne(site, waybillNo, occurredAt));
            } catch (BizException e) {
                rejected.add(new WaybillInboundRespVO.Rejected(
                        waybillNo, e.getErrorCode().code(), e.getMessage()));
            } catch (RuntimeException e) {
                rejected.add(new WaybillInboundRespVO.Rejected(
                        waybillNo, ErrorCode.INTERNAL.code(), "入站处理失败"));
            }
        }
        return new WaybillInboundRespVO(site.getSiteCode(), accepted, rejected);
    }

    public WaybillSiteRespVO locate(String waybillNo) {
        WaybillRow waybill = waybillMapper.findByNo(waybillNo)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        SiteOptionRow site = waybill.getCurrentSiteId() == null ? null
                : siteMapper.findById(waybill.getCurrentSiteId()).orElse(null);
        return new WaybillSiteRespVO(
                waybill.getWaybillNo(),
                waybill.getStatus(),
                WaybillService.statusName(waybill.getStatus()),
                site == null ? null : site.getSiteCode(),
                site == null ? null : site.getSiteName(),
                handoverMapper.findHandlerPhone(waybill.getWaybillId()).orElse(null));
    }
}
