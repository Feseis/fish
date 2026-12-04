package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 可选运输保障套餐。
 */
public final class InsuranceProduct {

    private final long insuranceProductId;
    private final String productName;
    private final BigDecimal coverageAmount;
    private final BigDecimal premiumAmount;

    public InsuranceProduct(long insuranceProductId, String productName,
                            BigDecimal coverageAmount, BigDecimal premiumAmount) {
        this.insuranceProductId = insuranceProductId;
        this.productName = productName;
        this.coverageAmount = coverageAmount;
        this.premiumAmount = premiumAmount;
    }

    public long getInsuranceProductId() {
        return this.insuranceProductId;
    }

    public String getProductName() {
        return this.productName;
    }

    public BigDecimal getCoverageAmount() {
        return this.coverageAmount;
    }

    public BigDecimal getPremiumAmount() {
        return this.premiumAmount;
    }
}
