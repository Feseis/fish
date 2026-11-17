package me.feseis.fish.logistics.vo.workbench;

import java.math.BigDecimal;
import java.util.List;

/**
 * 网点工作台可选的司机与车辆。
 */
public record HandoverResourcesRespVO(
        List<Driver> drivers,
        List<Vehicle> vehicles
) {

    public record Driver(
            String staffId,
            String staffName,
            String staffPhone,
            String siteId,
            String siteCode,
            String siteName,
            String currentSiteId,
            String currentSiteCode,
            String currentSiteName
    ) {
    }

    public record Vehicle(
            String vehicleId,
            String plateNo,
            Integer vehicleType,
            BigDecimal loadWeight,
            String siteId,
            String siteCode,
            String siteName,
            String currentSiteId,
            String currentSiteCode,
            String currentSiteName
    ) {
    }
}
