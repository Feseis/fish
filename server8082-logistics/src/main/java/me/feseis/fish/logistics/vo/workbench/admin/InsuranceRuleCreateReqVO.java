package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;

/**
 * 新增保价规则请求。
 */
public record InsuranceRuleCreateReqVO(
        BigDecimal rate,
        BigDecimal minFee,
        BigDecimal maxDeclaredValue
) {
}
