package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端保价规则。
 */
public record InsuranceRuleVO(
        Long insuranceRuleId,
        BigDecimal rate,
        BigDecimal minFee,
        BigDecimal maxDeclaredValue,
        Integer enabled,
        LocalDateTime createdAt
) {
}
