package me.feseis.fish.logistics.vo.waybill;

import jakarta.validation.constraints.NotBlank;

/**
 * 揽收超时回写入参。由定时任务按揽收截止时间触发。
 */
public record WaybillCollectTimeoutReqVO(

        @NotBlank(message = "运单 ID 不能为空")
        String waybillId
) {
}
