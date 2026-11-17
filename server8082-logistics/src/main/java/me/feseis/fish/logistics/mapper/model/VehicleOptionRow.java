package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;

import lombok.Data;

/**
 * 车辆选项行，带所属网点，供网点工作台选择车辆。
 */
@Data
public class VehicleOptionRow {
    private String vehicleId;
    private String plateNo;
    private Integer vehicleType;
    private BigDecimal loadWeight;
    private String siteId;
    private String siteCode;
    private String siteName;
    private String currentSiteId;
    private String currentSiteCode;
    private String currentSiteName;
}
