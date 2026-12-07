package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;

/**
 * 交接单列表行，带超时判定结果。
 */
public record WorkbenchHandoverItemVO(
        String handoverId,
        String handoverNo,
        String lineCode,
        Integer direction,
        String fromSiteCode,
        String fromSiteName,
        String toSiteCode,
        String toSiteName,
        String driverName,
        String driverStaffId,
        String driverStaffNo,
        String driverPhone,
        String driverSiteCode,
        String driverSiteName,
        String driverCurrentSiteCode,
        String driverCurrentSiteName,
        String vehiclePlate,
        Integer status,
        Integer transitHours,
        int totalItems,
        int loadedItems,
        LocalDateTime createdAt,
        LocalDateTime departedAt,
        LocalDateTime arrivedAt,
        boolean overdue,
        Long overdueMinutes
) {
}
