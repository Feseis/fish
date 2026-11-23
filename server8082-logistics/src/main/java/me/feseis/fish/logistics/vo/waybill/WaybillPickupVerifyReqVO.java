package me.feseis.fish.logistics.vo.waybill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 核验揽收：按卡片上的运单 ID 核验，输入用户发货码与身份证照片。
 */
public record WaybillPickupVerifyReqVO(

        @NotBlank(message = "发货码不能为空")
        @Pattern(regexp = "\\d{6}", message = "发货码为 6 位数字")
        String pickupCode,

        @NotBlank(message = "照片不能为空")
        @Size(max = 4_200_000, message = "照片过大")
        String photoBase64
) {
}
