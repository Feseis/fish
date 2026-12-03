package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;

/**
 * 新增/编辑车辆入参。
 */
public record WorkbenchVehicleSaveReqVO(
        String plateNo,
        Integer vehicleType,
        BigDecimal loadWeight,
        String siteId
) {
}
