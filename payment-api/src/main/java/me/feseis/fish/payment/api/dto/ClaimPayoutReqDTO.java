package me.feseis.fish.payment.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 理赔赔付入参。
 */
public record ClaimPayoutReqDTO(

        @NotBlank(message = "理赔单主键不能为空")
        @Size(max = 36, message = "理赔单主键过长")
        String claimId,

        @Size(max = 20, message = "理赔单号过长")
        String claimNo,

        @Size(max = 36, message = "运单主键过长")
        String waybillId,

        @NotNull(message = "赔付金额不能为空")
        @DecimalMin(value = "0.01", message = "赔付金额必须大于 0")
        @Digits(integer = 8, fraction = 2, message = "赔付金额最多 2 位小数")
        BigDecimal amount
) {
}
