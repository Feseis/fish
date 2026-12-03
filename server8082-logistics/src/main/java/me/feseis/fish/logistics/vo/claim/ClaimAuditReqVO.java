package me.feseis.fish.logistics.vo.claim;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 理赔审核通过入参。
 */
public record ClaimAuditReqVO(
        @NotNull(message = "核定金额不能为空")
        @DecimalMin(value = "0.01", message = "核定金额必须大于 0")
        @Digits(integer = 8, fraction = 2, message = "核定金额最多 2 位小数")
        BigDecimal approvedAmount,

        @Size(max = 255, message = "审核意见过长")
        String remark
) {
}
