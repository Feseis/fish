package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 网点在职快递员候选。
 */
@Data
public class DeliveryCourierRow {
    private String staffId;
    private String staffNo;
    private String staffName;
    private String staffPhone;
}
