package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;

/**
 * 管理端运单轨迹条目。
 */
public record WorkbenchTraceItemVO(
        Long traceId,
        Integer actionId,
        String actionName,
        Integer statusAfter,
        Integer bizStatusAfter,
        Integer operatorType,
        String operatorName,
        LocalDateTime occurredAt,
        String siteCode,
        String siteName
) {
}
