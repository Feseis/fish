package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 管理端运费规则行：price_rule 关联 freight_relation 取关系名。
 */
@Data
public class PriceRuleAdminRow {
    private Long priceRuleId;
    private Integer freightRelationId;
    private String relationName;
    private BigDecimal firstWeight;
    private BigDecimal firstPrice;
    private BigDecimal extraUnit;
    private BigDecimal extraPrice;
    private Integer enabled;
    private LocalDateTime createdAt;
}
