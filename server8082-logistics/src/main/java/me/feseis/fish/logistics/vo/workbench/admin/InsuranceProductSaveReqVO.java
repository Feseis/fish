package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 管理端保障套餐新增/编辑入参。
 */
public record InsuranceProductSaveReqVO(
        @NotBlank(message = "套餐名不能为空")
        @Size(max = 32, message = "套餐名过长")
        String productName,

        @NotNull(message = "保额不能为空")
        @DecimalMin(value = "0.01", message = "保额必须大于 0")
        @Digits(integer = 8, fraction = 2, message = "保额最多 2 位小数")
        BigDecimal coverageAmount,

        @NotNull(message = "保费不能为空")
        @DecimalMin(value = "0.01", message = "保费必须大于 0")
        @Digits(integer = 8, fraction = 2, message = "保费最多 2 位小数")
        BigDecimal premiumAmount,

        @Size(max = 255, message = "说明过长")
        String remark
) {
}
