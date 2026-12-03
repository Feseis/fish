package me.feseis.fish.logistics.vo.insurance;

import java.math.BigDecimal;

/**
 * 运单保障信息。
 */
public record WaybillInsuranceVO(
        Long insuranceProductId,
        String productName,
        BigDecimal coverageAmount,
        BigDecimal premiumAmount,
        Integer status
) {
}
