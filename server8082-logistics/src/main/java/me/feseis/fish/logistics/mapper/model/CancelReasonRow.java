package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * cancel_reason 查询行。
 */
@Data
public class CancelReasonRow {
    private Integer cancelReasonId;
    private String reasonName;
}
