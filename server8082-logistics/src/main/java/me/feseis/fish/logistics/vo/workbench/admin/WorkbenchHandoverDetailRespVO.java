package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交接单详情：基本信息与冻结清单。
 */
public record WorkbenchHandoverDetailRespVO(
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
        Long overdueMinutes,
        List<Item> items
) {

    public record Item(
            String waybillId,
            String waybillNo,
            LocalDateTime loadedAt,
            boolean loaded
    ) {
    }
}
