package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 运单保障单读写行。
 */
@Data
public class WaybillInsuranceRow {
    private String waybillInsuranceId;
    private String waybillId;
    private Long insuranceProductId;
    private String productNameSnapshot;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private Integer status;
    private LocalDateTime insuredAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
}
