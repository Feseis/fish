package me.feseis.fish.logistics.vo.waybill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 支付服务通知运单支付超时，物流侧执行系统取消。
 */
public record WaybillPaymentTimeoutReqVO(

        @NotBlank(message = "运单不能为空")
        @Size(max = 36, message = "运单 ID 长度不合法")
        String waybillId
) {
}
