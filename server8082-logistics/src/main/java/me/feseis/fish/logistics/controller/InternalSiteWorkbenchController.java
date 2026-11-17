package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.SiteWorkbenchService;
import me.feseis.fish.logistics.vo.workbench.HandoverResourcesRespVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateRespVO;
import me.feseis.fish.logistics.vo.workbench.SiteStoredWaybillsRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：网点工作台。当前不鉴权，仅限局域网演示。
 */
@RestController
@RequiredArgsConstructor
public class InternalSiteWorkbenchController {

    private final SiteWorkbenchService siteWorkbenchService;

    @GetMapping("/logistics/internal/sites/{siteCode}/stored-waybills")
    public SiteStoredWaybillsRespVO storedWaybills(@PathVariable String siteCode) {
        return siteWorkbenchService.storedWaybills(siteCode);
    }

    @GetMapping("/logistics/internal/handover-resources")
    public HandoverResourcesRespVO resources() {
        return siteWorkbenchService.resources();
    }

    @PostMapping("/logistics/internal/sites/{siteCode}/handovers")
    public SiteHandoverCreateRespVO createHandovers(
            @PathVariable String siteCode,
            @Valid @RequestBody SiteHandoverCreateReqVO req) {
        return siteWorkbenchService.createHandovers(siteCode, req);
    }
}
