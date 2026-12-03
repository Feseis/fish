package me.feseis.fish.logistics.vo.insurance;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 保障试算入参。
 */
public record InsuranceQuoteReqVO(
        @NotNull(message = "保障套餐不能为空")
        @Min(value = 1, message = "保障套餐不合法")
        Long insuranceProductId
) {
}
