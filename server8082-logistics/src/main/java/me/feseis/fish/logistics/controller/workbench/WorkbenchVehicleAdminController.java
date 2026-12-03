package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.VehicleAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchVehicleSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchVehicleStatusReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchVehicleVO;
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
 * 管理端车辆：列表、新增、编辑与状态切换。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchVehicleAdminController {

    private final VehicleAdminService vehicleService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/vehicles")
    public WorkbenchPageVO<WorkbenchVehicleVO> list(
            @RequestParam(required = false) String siteCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return vehicleService.list(siteCode, status, keyword, page, size);
    }

    @PostMapping("/vehicles")
    public WorkbenchVehicleVO create(
            @RequestBody WorkbenchVehicleSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchVehicleVO vo = vehicleService.create(req);
        auditService.record(phone, name, "VEHICLE_CREATE", "VEHICLE", vo.vehicleId(),
                "新增车辆 " + vo.plateNo());
        return vo;
    }

    @PutMapping("/vehicles/{vehicleId}")
    public WorkbenchVehicleVO update(
            @PathVariable String vehicleId,
            @RequestBody WorkbenchVehicleSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchVehicleVO vo = vehicleService.update(vehicleId, req);
        auditService.record(phone, name, "VEHICLE_UPDATE", "VEHICLE", vehicleId,
                "编辑车辆 " + vo.plateNo());
        return vo;
    }

    @PostMapping("/vehicles/{vehicleId}/status")
    public WorkbenchVehicleVO setStatus(
            @PathVariable String vehicleId,
            @RequestBody WorkbenchVehicleStatusReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchVehicleVO vo = vehicleService.setStatus(vehicleId, req.status());
        auditService.record(phone, name, "VEHICLE_STATUS", "VEHICLE", vehicleId,
                "车辆 " + vo.plateNo() + " 状态改为 " + statusLabel(vo.status()));
        return vo;
    }

    private static String statusLabel(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 1 -> "可用";
            case 2 -> "维修";
            case 3 -> "停用";
            default -> "未知";
        };
    }
}
