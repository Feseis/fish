package me.feseis.fish.logistics.controller.workbench;

import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.workbench.admin.AuditLogService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchAuditLogListRespVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端审计日志查询。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchAuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping("/audit-logs")
    public WorkbenchAuditLogListRespVO list(
            @RequestParam(required = false) String operatorPhone,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return auditLogService.list(operatorPhone, action, from, to, page, size);
    }
}
