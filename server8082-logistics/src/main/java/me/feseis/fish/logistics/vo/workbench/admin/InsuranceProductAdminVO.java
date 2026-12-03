package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端保障套餐。
 */
public record InsuranceProductAdminVO(
        Long insuranceProductId,
        String productName,
        BigDecimal coverageAmount,
        BigDecimal premiumAmount,
        Integer enabled,
        String remark,
        LocalDateTime createdAt
) {
}
