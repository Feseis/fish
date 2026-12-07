package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * delivery_task 行。插入与查询复用，字段与列一一对应。
 */
@Data
public class DeliveryTaskRow {
    private String deliveryTaskId;
    private String deliveryTaskNo;
    private String siteId;
    private String courierStaffId;
    private String courierName;
    private String courierPhone;
    private String areaSummary;
    private Integer status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
