package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.WaybillInboundService;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillSiteRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：网点扫描机入站与运单当前网点查询。当前不鉴权，内部令牌另行接入。
 */
@RestController
@RequiredArgsConstructor
public class InternalSiteWaybillController {

    private static final String INBOUND = "/logistics/internal/site/waybills/inbound";
    private static final String SITE = "/logistics/internal/waybills/{waybillNo}/site";

    private final WaybillInboundService waybillInboundService;

    @PostMapping(INBOUND)
    public WaybillInboundRespVO inbound(@Valid @RequestBody WaybillInboundReqVO req) {
        return waybillInboundService.inbound(req);
    }

    @GetMapping(SITE)
    public WaybillSiteRespVO site(@PathVariable String waybillNo) {
        return waybillInboundService.locate(waybillNo);
    }
}
