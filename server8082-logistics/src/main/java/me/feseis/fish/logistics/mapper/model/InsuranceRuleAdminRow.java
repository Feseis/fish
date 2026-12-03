package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 管理端保价规则行。
 */
@Data
public class InsuranceRuleAdminRow {
    private Long insuranceRuleId;
    private BigDecimal rate;
    private BigDecimal minFee;
    private BigDecimal maxDeclaredValue;
    private Integer enabled;
    private LocalDateTime createdAt;
}
