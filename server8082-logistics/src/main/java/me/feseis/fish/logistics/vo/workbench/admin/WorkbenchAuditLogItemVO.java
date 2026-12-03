package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;

/**
 * 管理端审计日志条目。
 */
public record WorkbenchAuditLogItemVO(
        Long id,
        String operatorPhone,
        String operatorName,
        String action,
        String targetType,
        String targetId,
        String detail,
        LocalDateTime createdAt
) {
}
