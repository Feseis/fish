package me.feseis.fish.logistics.vo.waybill;

import jakarta.validation.constraints.NotBlank;

/**
 * 退款完成回写入参。由 payment 的 outbox 投递调用。
 */
public record WaybillRefundDoneReqVO(

        @NotBlank(message = "运单 ID 不能为空")
        String waybillId
) {
}
