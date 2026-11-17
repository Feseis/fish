package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 员工选项行，带所属网点，供网点工作台选择司机。
 */
@Data
public class StaffOptionRow {
    private String staffId;
    private String staffName;
    private String staffPhone;
    private Integer staffRole;
    private String siteId;
    private String siteCode;
    private String siteName;
    private String currentSiteId;
    private String currentSiteCode;
    private String currentSiteName;
}
