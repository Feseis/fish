package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 工作台审计行。
 */
@Data
public class WorkbenchAuditRow {
    private Long workbenchAuditLogId;
    private String operatorPhone;
    private String operatorName;
    private String action;
    private String targetType;
    private String targetId;
    private String detail;
    private LocalDateTime createdAt;
}
