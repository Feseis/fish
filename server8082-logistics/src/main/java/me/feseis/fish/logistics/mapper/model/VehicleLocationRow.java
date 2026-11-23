package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 车辆当前位置行，供工作台复位预览。
 */
@Data
public class VehicleLocationRow {
    private String vehicleId;
    private String plateNo;
    private Integer vehicleType;
    private Integer status;
    private String siteId;
    private String siteCode;
    private String siteName;
    private String currentSiteId;
    private String currentSiteCode;
    private String currentSiteName;
    private Boolean occupied;
}
