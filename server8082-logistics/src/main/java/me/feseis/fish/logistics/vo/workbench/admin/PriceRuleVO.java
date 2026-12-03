package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端运费规则。
 */
public record PriceRuleVO(
        Long priceRuleId,
        Integer freightRelationId,
        String relationName,
        BigDecimal firstWeight,
        BigDecimal firstPrice,
        BigDecimal extraUnit,
        BigDecimal extraPrice,
        Integer enabled,
        LocalDateTime createdAt
) {
}
