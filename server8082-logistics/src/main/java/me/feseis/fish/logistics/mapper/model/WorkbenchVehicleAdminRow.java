package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 管理端车辆列表行：归属网点与当前位置。
 */
@Data
public class WorkbenchVehicleAdminRow {
    private String vehicleId;
    private String plateNo;
    private Integer vehicleType;
    private BigDecimal loadWeight;
    private String siteId;
    private String siteCode;
    private String siteName;
    private Integer status;
    private String currentSiteId;
    private String currentSiteCode;
    private String currentSiteName;
}
