package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 司机当前位置行，供工作台复位预览。
 */
@Data
public class DriverLocationRow {
    private String staffId;
    private String staffNo;
    private String staffName;
    private String staffPhone;
    private String siteId;
    private String siteCode;
    private String siteName;
    private String currentSiteId;
    private String currentSiteCode;
    private String currentSiteName;
    private Boolean occupied;
}
