package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 管理端交接单查询行。
 */
@Data
public class WorkbenchHandoverRow {
    private String handoverId;
    private String handoverNo;
    private String lineCode;
    private Integer direction;
    private String fromSiteId;
    private String fromSiteCode;
    private String fromSiteName;
    private String toSiteId;
    private String toSiteCode;
    private String toSiteName;
    private String driverName;
    private String driverStaffId;
    private String driverStaffNo;
    private String driverPhone;
    private String driverSiteCode;
    private String driverSiteName;
    private String driverCurrentSiteCode;
    private String driverCurrentSiteName;
    private String vehiclePlate;
    private Integer status;
    private Integer transitHours;
    private Integer totalItems;
    private Integer loadedItems;
    private LocalDateTime createdAt;
    private LocalDateTime departedAt;
    private LocalDateTime arrivedAt;
}
