package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 智能下单试算结果，金额单位元。
 */
public final class AiQuote {

    private final BigDecimal freightAmount;
    private final BigDecimal totalAmount;
    private final int relationId;

    public AiQuote(BigDecimal freightAmount, BigDecimal totalAmount, int relationId) {
        this.freightAmount = freightAmount;
        this.totalAmount = totalAmount;
        this.relationId = relationId;
    }

    public BigDecimal getFreightAmount() {
        return this.freightAmount;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public int getRelationId() {
        return this.relationId;
    }
}
