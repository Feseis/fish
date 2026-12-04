package me.feseis.fish.logistics.support;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.VehicleMapper;
import me.feseis.fish.logistics.mapper.model.StaffOptionRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import me.feseis.fish.logistics.mapper.model.VehicleOptionRow;
import org.springframework.stereotype.Component;

/**
 * 交接单资源校验：司机/车辆必须位于候选网点，且未被其他未完成交接单占用。
 */
@Component
@RequiredArgsConstructor
public class HandoverResourceGuard {

    private static final int STAFF_ROLE_DRIVER = 3;

    private final StaffMapper staffMapper;
    private final VehicleMapper vehicleMapper;
    private final HandoverMapper handoverMapper;
    private final HandoverResourceRule resourceRule;

    public StaffOptionRow requireDriver(TransportLineRow line, String driverStaffId) {
        StaffOptionRow driver = staffMapper.findOnDutyByIdForUpdate(driverStaffId)
                .orElseThrow(() -> BizException.of(
                        ErrorCode.STAFF_FORBIDDEN, "司机不存在或已离职"));
        if (!Integer.valueOf(STAFF_ROLE_DRIVER).equals(driver.getStaffRole())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "所选员工不是司机");
        }
        List<String> candidateSiteIds = resourceRule.candidateSiteIds(line);
        // 与装车校验保持一致：按归属网点筛选，避免“可选但装车 403”
        if (!candidateSiteIds.contains(driver.getSiteId())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "司机归属网点不在可用网点");
        }
        if (handoverMapper.countActiveByDriver(driverStaffId) > 0) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID,
                    "司机已在其他未完成交接单");
        }
        return driver;
    }

    public VehicleOptionRow requireVehicle(TransportLineRow line, String vehicleId) {
        VehicleOptionRow vehicle = vehicleMapper.findAvailableByIdForUpdate(vehicleId)
                .orElseThrow(() -> BizException.of(
                        ErrorCode.NOT_FOUND, "车辆不存在或不可用"));
        List<String> candidateSiteIds = resourceRule.candidateSiteIds(line);
        if (!candidateSiteIds.contains(vehicle.getCurrentSiteId())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "车辆当前位置不在可用网点");
        }
        if (handoverMapper.countActiveByVehicle(vehicleId) > 0) {
            throw BizException.of(ErrorCode.HANDOVER_STATUS_INVALID,
                    "车辆已在其他未完成交接单");
        }
        return vehicle;
    }
}
