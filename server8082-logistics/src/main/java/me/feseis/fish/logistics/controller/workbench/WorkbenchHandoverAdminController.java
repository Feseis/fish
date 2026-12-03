package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.HandoverAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.HandoverVoidReqVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端交接单作废。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchHandoverAdminController {

    private final HandoverAdminService handoverAdminService;
    private final WorkbenchAuditService auditService;

    @PostMapping("/handovers/{handoverId}/void")
    public void voidHandover(
            @PathVariable String handoverId,
            @RequestBody(required = false) HandoverVoidReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        handoverAdminService.voidHandover(handoverId);
        String reason = req == null || req.reason() == null || req.reason().isBlank()
                ? "管理员手动作废" : req.reason().trim();
        auditService.record(phone, name, "HANDOVER_VOID", "HANDOVER", handoverId, reason);
    }
}
