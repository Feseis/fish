package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * delivery_task_item 行。
 */
@Data
public class DeliveryTaskItemRow {
    private Long id;
    private String deliveryTaskId;
    private String waybillId;
    private Integer sortNo;
    private Integer active;
    private Integer result;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
