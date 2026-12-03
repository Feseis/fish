package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 审计日志分页列表。
 */
public record WorkbenchAuditLogListRespVO(
        List<WorkbenchAuditLogItemVO> items,
        long total,
        int page,
        int size
) {
}
