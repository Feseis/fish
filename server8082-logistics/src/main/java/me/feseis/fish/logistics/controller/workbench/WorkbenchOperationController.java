package me.feseis.fish.logistics.controller.workbench;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.service.SiteWorkbenchService;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.vo.staff.SiteOptionVO;
import me.feseis.fish.logistics.vo.workbench.HandoverResourcesRespVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.SiteHandoverCreateRespVO;
import me.feseis.fish.logistics.vo.workbench.SiteStoredWaybillsRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端网点作业：复用现有网点工作台服务，仅把入口挪到鉴权前缀下。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchOperationController {

    private final SiteWorkbenchService siteWorkbenchService;
    private final SiteMapper siteMapper;
    private final WorkbenchAuditService auditService;

    @GetMapping("/sites")
    public List<SiteOptionVO> sites() {
        return siteMapper.listAll().stream()
                .map(row -> new SiteOptionVO(row.getSiteId(), row.getSiteCode(), row.getSiteName(),
                        row.getSiteType(), row.getEnabled()))
                .toList();
    }

    @GetMapping("/sites/{siteCode}/stored-waybills")
    public SiteStoredWaybillsRespVO storedWaybills(@PathVariable String siteCode) {
        return siteWorkbenchService.storedWaybills(siteCode);
    }

    @GetMapping("/handover-resources")
    public HandoverResourcesRespVO resources() {
        return siteWorkbenchService.resources();
    }

    @PostMapping("/sites/{siteCode}/handovers")
    public SiteHandoverCreateRespVO createHandovers(
            @PathVariable String siteCode,
            @Valid @RequestBody SiteHandoverCreateReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        SiteHandoverCreateRespVO result = siteWorkbenchService.createHandovers(siteCode, req);
        long success = result.results().stream()
                .filter(SiteHandoverCreateRespVO.Result::success)
                .count();
        auditService.record(phone, name, "HANDOVER_CREATE", "SITE", siteCode,
                "成功 " + success + " 条，共 " + result.results().size() + " 条");
        return result;
    }
}
