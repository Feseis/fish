package me.feseis.fish.logistics.vo.insurance;

import java.math.BigDecimal;

/**
 * 保障试算结果：固定保费与最高保额。
 */
public record InsuranceQuoteRespVO(
        Long insuranceProductId,
        String productName,
        BigDecimal coverageAmount,
        BigDecimal premiumAmount
) {
}
