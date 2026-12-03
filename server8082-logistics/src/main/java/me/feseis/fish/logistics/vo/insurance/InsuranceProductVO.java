package me.feseis.fish.logistics.vo.insurance;

import java.math.BigDecimal;

/**
 * 可选运输保障套餐。
 */
public record InsuranceProductVO(
        Long insuranceProductId,
        String productName,
        BigDecimal coverageAmount,
        BigDecimal premiumAmount
) {
}
