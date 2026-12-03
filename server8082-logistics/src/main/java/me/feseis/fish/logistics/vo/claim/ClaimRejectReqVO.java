package me.feseis.fish.logistics.vo.claim;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 理赔驳回入参。
 */
public record ClaimRejectReqVO(
        @NotBlank(message = "驳回原因不能为空")
        @Size(max = 255, message = "驳回原因过长")
        String reason
) {
}
