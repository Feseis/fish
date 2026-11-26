package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 司机视角的交接单行，带线路与起终点名称、装车进度。
 */
@Data
public class StaffHandoverRow {
    private String handoverId;
    private String handoverNo;
    private String lineCode;
    private String fromSiteId;
    private String fromSiteName;
    private String toSiteId;
    private String toSiteName;
    private Integer status;
    private Integer direction;
    private String vehiclePlate;
    private String driverName;
    private LocalDateTime departedAt;
    private LocalDateTime arrivedAt;
    private Integer totalItems;
    private Integer loadedItems;
}
