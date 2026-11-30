package me.feseis.fish.payment.vo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 收银台切换支付渠道。
 */
public record PaymentSwitchChannelReqVO(

        @NotNull(message = "支付渠道不能为空")
        @Min(value = 1, message = "支付渠道不合法")
        @Max(value = 2, message = "支付渠道不合法")
        Integer payChannel
) {
}
