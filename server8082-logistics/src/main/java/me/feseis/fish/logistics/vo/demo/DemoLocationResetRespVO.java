package me.feseis.fish.logistics.vo.demo;

import java.util.List;

/**
 * 司机与车辆位置复位结果；dryRun=true 时只返回预览，不执行更新。
 */
public record DemoLocationResetRespVO(
        boolean dryRun,
        int driverResetCount,
        int vehicleResetCount,
        List<Driver> driversToReset,
        List<Driver> driversSkipped,
        List<Vehicle> vehiclesToReset,
        List<Vehicle> vehiclesSkipped
) {

    public record Driver(
            String staffId,
            String staffNo,
            String staffName,
            String staffPhone,
            String siteCode,
            String siteName,
            String currentSiteCode,
            String currentSiteName
    ) {
    }

    public record Vehicle(
            String vehicleId,
            String plateNo,
            Integer vehicleType,
            Integer status,
            String siteCode,
            String siteName,
            String currentSiteCode,
            String currentSiteName
    ) {
    }
}
