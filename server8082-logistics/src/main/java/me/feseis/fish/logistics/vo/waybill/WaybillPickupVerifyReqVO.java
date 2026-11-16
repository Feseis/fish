package me.feseis.fish.logistics.vo.waybill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 核验揽收：揽收员手动输入运单号与用户发货码。
 */
public record WaybillPickupVerifyReqVO(

        @NotBlank(message = "运单号不能为空")
        @Size(max = 20, message = "运单号过长")
        String waybillNo,

        @NotBlank(message = "发货码不能为空")
        @Pattern(regexp = "\\d{6}", message = "发货码为 6 位数字")
        String pickupCode
) {
}
