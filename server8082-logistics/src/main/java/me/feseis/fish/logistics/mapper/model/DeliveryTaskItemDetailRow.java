package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 派送任务清单明细行，关联运单快照字段。
 */
@Data
public class DeliveryTaskItemDetailRow {
    private Long id;
    private String waybillId;
    private String waybillNo;
    private Integer sortNo;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String itemName;
    private BigDecimal itemWeight;
    private Integer payMethod;
    private Integer bizStatus;
    private Boolean requiresReceiverCode;
    private Integer result;
    private LocalDateTime finishedAt;
}
