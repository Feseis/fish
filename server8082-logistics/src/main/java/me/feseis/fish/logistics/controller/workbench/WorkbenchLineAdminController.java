package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.LineAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLineSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLineVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchRouteSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchRouteVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端运输线路与路由规则。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchLineAdminController {

    private final LineAdminService lineService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/lines")
    public WorkbenchPageVO<WorkbenchLineVO> listLines(
            @RequestParam(required = false) Integer lineType,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return lineService.listLines(lineType, enabled, keyword, page, size);
    }

    @PostMapping("/lines")
    public WorkbenchLineVO createLine(
            @RequestBody WorkbenchLineSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchLineVO vo = lineService.createLine(req);
        auditService.record(phone, name, "LINE_CREATE", "LINE", vo.lineId(),
                "新增线路 " + vo.lineCode());
        return vo;
    }

    @PutMapping("/lines/{lineId}")
    public WorkbenchLineVO updateLine(
            @PathVariable String lineId,
            @RequestBody WorkbenchLineSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchLineVO vo = lineService.updateLine(lineId, req);
        auditService.record(phone, name, "LINE_UPDATE", "LINE", lineId,
                "编辑线路 " + vo.lineCode());
        return vo;
    }

    @PostMapping("/lines/{lineId}/enabled")
    public WorkbenchLineVO setLineEnabled(
            @PathVariable String lineId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchLineVO vo = lineService.setLineEnabled(lineId, req.enabled());
        boolean enabled = vo.enabled() != null && vo.enabled() == 1;
        auditService.record(phone, name, enabled ? "LINE_ENABLE" : "LINE_DISABLE", "LINE",
                lineId, (enabled ? "启用线路 " : "停用线路 ") + vo.lineCode());
        return vo;
    }

    @GetMapping("/routes")
    public WorkbenchPageVO<WorkbenchRouteVO> listRoutes(
            @RequestParam(required = false) String siteCode,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return lineService.listRoutes(siteCode, enabled, page, size);
    }

    @PostMapping("/routes")
    public WorkbenchRouteVO createRoute(
            @RequestBody WorkbenchRouteSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchRouteVO vo = lineService.createRoute(req);
        auditService.record(phone, name, "ROUTE_CREATE", "ROUTE", vo.routeId(),
                "新增路由 " + vo.siteCode() + " → " + vo.destAdcodePrefix());
        return vo;
    }

    @PutMapping("/routes/{routeId}")
    public WorkbenchRouteVO updateRoute(
            @PathVariable String routeId,
            @RequestBody WorkbenchRouteSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchRouteVO vo = lineService.updateRoute(routeId, req);
        auditService.record(phone, name, "ROUTE_UPDATE", "ROUTE", routeId,
                "编辑路由 " + vo.siteCode() + " → " + vo.destAdcodePrefix());
        return vo;
    }

    @PostMapping("/routes/{routeId}/enabled")
    public WorkbenchRouteVO setRouteEnabled(
            @PathVariable String routeId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchRouteVO vo = lineService.setRouteEnabled(routeId, req.enabled());
        boolean enabled = vo.enabled() != null && vo.enabled() == 1;
        auditService.record(phone, name, enabled ? "ROUTE_ENABLE" : "ROUTE_DISABLE", "ROUTE",
                routeId, (enabled ? "启用路由 " : "停用路由 ")
                        + vo.siteCode() + " → " + vo.destAdcodePrefix());
        return vo;
    }
}
