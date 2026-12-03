package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;

/**
 * 管理端员工列表项。
 */
public record WorkbenchStaffVO(
        String staffId,
        String staffNo,
        String staffName,
        String staffPhone,
        Integer staffRole,
        String siteId,
        String siteCode,
        String siteName,
        Integer enabled,
        LocalDateTime hiredAt,
        LocalDateTime leftAt
) {
}
