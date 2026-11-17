package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 交接单明细行。清单在创建交接单时生成，loadedAt 为空表示待装车。
 */
@Data
public class HandoverItemRow {
    private String handoverItemId;
    private String handoverId;
    private String handoverNo;
    private String waybillId;
    private String waybillNo;
    private LocalDateTime loadedAt;
}
