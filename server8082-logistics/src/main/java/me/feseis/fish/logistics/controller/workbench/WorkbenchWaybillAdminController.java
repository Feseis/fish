package me.feseis.fish.logistics.controller.workbench;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.WaybillLostService;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.WaybillAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.WaybillLostReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchTraceItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillDetailRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillListRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillOperationVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端运单监管：列表、详情、轨迹与解除异常。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchWaybillAdminController {

    private final WaybillAdminService waybillAdminService;
    private final WaybillLostService waybillLostService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/waybills")
    public WorkbenchWaybillListRespVO list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer bizStatus,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(required = false) String siteCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return waybillAdminService.list(keyword, status, bizStatus, payStatus, siteCode,
                from, to, page, size);
    }

    @GetMapping("/waybills/{waybillId}")
    public WorkbenchWaybillDetailRespVO detail(@PathVariable String waybillId) {
        return waybillAdminService.detail(waybillId);
    }

    @GetMapping("/waybills/{waybillId}/trace")
    public List<WorkbenchTraceItemVO> trace(@PathVariable String waybillId) {
        return waybillAdminService.trace(waybillId);
    }

    @PostMapping("/waybills/{waybillId}/lost")
    public WorkbenchWaybillOperationVO markLost(
            @PathVariable String waybillId,
            @RequestBody(required = false) WaybillLostReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchWaybillOperationVO result = waybillLostService.markLost(waybillId, name,
                req == null ? null : req.remark());
        auditService.record(phone, name, "WAYBILL_LOST", "WAYBILL", waybillId,
                "登记丢件：" + result.waybillNo());
        return result;
    }

    @PostMapping("/waybills/{waybillId}/exception/resolve")
    public WorkbenchWaybillOperationVO resolveException(
            @PathVariable String waybillId,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchWaybillOperationVO result = waybillAdminService.resolveException(waybillId, name);
        auditService.record(phone, name, "WAYBILL_EXCEPTION_RESOLVE", "WAYBILL", waybillId,
                "解除异常：" + result.waybillNo());
        return result;
    }
}
