package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 运费试算结果。金额单位元，展示时统一保留 2 位小数。
 */
public final class PriceQuote {

    private final BigDecimal freightAmount;
    private final BigDecimal totalAmount;

    public PriceQuote(BigDecimal freightAmount, BigDecimal totalAmount) {
        this.freightAmount = freightAmount;
        this.totalAmount = totalAmount;
    }

    public BigDecimal getFreightAmount() {
        return this.freightAmount;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }
}
