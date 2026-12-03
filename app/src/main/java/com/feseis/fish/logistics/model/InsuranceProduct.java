package com.feseis.fish.logistics.model;

/**
 * 可选运输保障套餐。
 */
public final class InsuranceProduct {

    private final long insuranceProductId;
    private final String productName;
    private final double coverageAmount;
    private final double premiumAmount;

    public InsuranceProduct(long insuranceProductId, String productName,
                            double coverageAmount, double premiumAmount) {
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

    public double getCoverageAmount() {
        return this.coverageAmount;
    }

    public double getPremiumAmount() {
        return this.premiumAmount;
    }
}
