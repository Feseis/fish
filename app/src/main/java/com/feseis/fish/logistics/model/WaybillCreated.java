package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 下单结果。金额以后端返回为准。
 */
public final class WaybillCreated {

    private final String waybillId;
    private final String waybillNo;
    private final int status;
    private final BigDecimal totalAmount;

    public WaybillCreated(String waybillId, String waybillNo, int status, BigDecimal totalAmount) {
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public String getWaybillId() {
        return this.waybillId;
    }

    public String getWaybillNo() {
        return this.waybillNo;
    }

    public int getStatus() {
        return this.status;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }
}
