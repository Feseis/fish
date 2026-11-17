package me.feseis.fish.logistics.vo.handover;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 装车：逐票扫描，一次一个运单号，必须在本交接单清单内。
 */
public record HandoverLoadReqVO(

        @NotBlank(message = "运单号不能为空")
        @Size(max = 20, message = "运单号过长")
        String waybillNo
) {
}
