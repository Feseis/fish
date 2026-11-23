package me.feseis.fish.logistics.service;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.model.DriverLocationRow;
import me.feseis.fish.logistics.mapper.model.VehicleLocationRow;
import me.feseis.fish.logistics.vo.demo.DemoLocationResetRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 工作台演示工具：空闲司机与车辆位置复位。
 */
@Service
@RequiredArgsConstructor
public class DemoLocationService {

    private final StaffMapper staffMapper;
    private final VehicleMapper vehicleMapper;

    @Transactional
    public DemoLocationResetRespVO reset(boolean dryRun) {
        List<DemoLocationResetRespVO.Driver> driversToReset = new ArrayList<>();
        List<DemoLocationResetRespVO.Driver> driversSkipped = new ArrayList<>();
        for (DriverLocationRow row : staffMapper.listDriversWithLocation()) {
            if (!needsReset(row.getSiteId(), row.getCurrentSiteId())) {
                continue;
            }
            if (Boolean.TRUE.equals(row.getOccupied())) {
                driversSkipped.add(toDriver(row));
            } else {
                driversToReset.add(toDriver(row));
            }
        }

        List<DemoLocationResetRespVO.Vehicle> vehiclesToReset = new ArrayList<>();
        List<DemoLocationResetRespVO.Vehicle> vehiclesSkipped = new ArrayList<>();
        for (VehicleLocationRow row : vehicleMapper.listAllWithLocation()) {
            if (!needsReset(row.getSiteId(), row.getCurrentSiteId())) {
                continue;
            }
            if (Boolean.TRUE.equals(row.getOccupied())) {
                vehiclesSkipped.add(toVehicle(row));
            } else {
                vehiclesToReset.add(toVehicle(row));
            }
        }

        int driverResetCount = 0;
        int vehicleResetCount = 0;
        if (!dryRun) {
            driverResetCount = staffMapper.resetIdleDriverCurrentSite();
            vehicleResetCount = vehicleMapper.resetIdleCurrentSite();
        }

        return new DemoLocationResetRespVO(dryRun, driverResetCount, vehicleResetCount,
                driversToReset, driversSkipped, vehiclesToReset, vehiclesSkipped);
    }

    private static boolean needsReset(String siteId, String currentSiteId) {
        return currentSiteId == null || !currentSiteId.equals(siteId);
    }

    private static DemoLocationResetRespVO.Driver toDriver(DriverLocationRow row) {
        return new DemoLocationResetRespVO.Driver(
                row.getStaffId(), row.getStaffNo(), row.getStaffName(), row.getStaffPhone(),
                row.getSiteCode(), row.getSiteName(),
                row.getCurrentSiteCode(), row.getCurrentSiteName());
    }

    private static DemoLocationResetRespVO.Vehicle toVehicle(VehicleLocationRow row) {
        return new DemoLocationResetRespVO.Vehicle(
                row.getVehicleId(), row.getPlateNo(), row.getVehicleType(), row.getStatus(),
                row.getSiteCode(), row.getSiteName(),
                row.getCurrentSiteCode(), row.getCurrentSiteName());
    }
}
