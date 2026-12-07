package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 运单当前占用的派送清单行，连同任务状态与快递员，用于签收/异常守卫。
 */
@Data
public class DeliveryTaskActiveItemRow {
    private Long id;
    private String deliveryTaskId;
    private String waybillId;
    private Integer active;
    private Integer taskStatus;
    private String courierStaffId;
}
