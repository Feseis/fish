package com.feseis.fish.logistics.model;

/**
 * 当前账号的在职员工信息，用于决定是否显示物流入口。
 */
public final class StaffMe {

    private final String staffId;
    private final String staffNo;
    private final String staffName;
    private final int staffRole;
    private final String siteId;
    private final String siteCode;
    private final String siteName;
    private final int siteType;

    public StaffMe(String staffId, String staffNo, String staffName, int staffRole,
                   String siteId, String siteCode, String siteName, int siteType) {
        this.staffId = staffId;
        this.staffNo = staffNo;
        this.staffName = staffName;
        this.staffRole = staffRole;
        this.siteId = siteId;
        this.siteCode = siteCode;
        this.siteName = siteName;
        this.siteType = siteType;
    }

    public String getStaffId() {
        return this.staffId;
    }

    public String getStaffNo() {
        return this.staffNo;
    }

    public String getStaffName() {
        return this.staffName;
    }

    public int getStaffRole() {
        return this.staffRole;
    }

    public String getSiteId() {
        return this.siteId;
    }

    public String getSiteCode() {
        return this.siteCode;
    }

    public String getSiteName() {
        return this.siteName;
    }

    public int getSiteType() {
        return this.siteType;
    }
}
