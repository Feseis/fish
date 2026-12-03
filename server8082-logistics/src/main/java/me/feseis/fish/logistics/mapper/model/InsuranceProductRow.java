package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 运输保障套餐读写行。
 */
@Data
public class InsuranceProductRow {
    private Long insuranceProductId;
    private String productName;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private Integer enabled;
    private String remark;
    private LocalDateTime createdAt;
}
