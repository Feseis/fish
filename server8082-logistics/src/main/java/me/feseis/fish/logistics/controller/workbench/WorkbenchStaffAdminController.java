package me.feseis.fish.logistics.controller.workbench;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.StaffAdminService;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueReqVO;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchStaffUpdateReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchStaffVO;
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
 * 管理端员工：列表、角色归属调整、离职复职与培训凭证签发。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchStaffAdminController {

    private final StaffAdminService staffService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/staff")
    public WorkbenchPageVO<WorkbenchStaffVO> list(
            @RequestParam(required = false) String siteCode,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return staffService.list(siteCode, role, enabled, keyword, page, size);
    }

    @PutMapping("/staff/{staffId}")
    public WorkbenchStaffVO update(
            @PathVariable String staffId,
            @RequestBody WorkbenchStaffUpdateReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchStaffVO vo = staffService.update(staffId, req);
        auditService.record(phone, name, "STAFF_UPDATE", "STAFF", staffId,
                "调整员工 " + vo.staffNo() + "：角色 " + vo.staffRole() + "，网点 " + vo.siteCode());
        return vo;
    }

    @PostMapping("/staff/{staffId}/enabled")
    public WorkbenchStaffVO setEnabled(
            @PathVariable String staffId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WorkbenchStaffVO vo = staffService.setEnabled(staffId, req.enabled());
        boolean enabled = vo.enabled() != null && vo.enabled() == 1;
        auditService.record(phone, name, enabled ? "STAFF_REHIRE" : "STAFF_LEAVE", "STAFF",
                staffId, (enabled ? "复职 " : "离职 ") + vo.staffNo());
        return vo;
    }

    @PostMapping("/staff/trainings")
    public StaffTrainingIssueRespVO issueTraining(
            @Valid @RequestBody StaffTrainingIssueReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        StaffTrainingIssueRespVO vo = staffService.issueTraining(req);
        auditService.record(phone, name, "STAFF_TRAINING", "STAFF", req.phone(),
                "签发培训凭证：岗位 " + req.staffRole() + "，网点 " + req.siteCode()
                        + "，凭证 " + vo.voucherCode());
        return vo;
    }
}
