package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 派送任务列表行：任务字段 + 清单票数统计。
 */
@Data
public class DeliveryTaskListRow {
    private String deliveryTaskId;
    private String deliveryTaskNo;
    private String siteId;
    private String siteCode;
    private String courierStaffId;
    private String courierName;
    private String courierPhone;
    private String areaSummary;
    private Integer status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String createdByName;
    private LocalDateTime createdAt;
    private Integer totalItems;
    private Integer signedItems;
    private Integer failedItems;
}
