package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;

/**
 * 管理端车辆列表项。
 */
public record WorkbenchVehicleVO(
        String vehicleId,
        String plateNo,
        Integer vehicleType,
        BigDecimal loadWeight,
        String siteId,
        String siteCode,
        String siteName,
        Integer status,
        String currentSiteId,
        String currentSiteCode,
        String currentSiteName
) {
}
