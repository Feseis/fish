package me.feseis.fish.logistics.vo.workbench.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 交接单作废请求，原因必填，1-100 字。
 */
public record HandoverVoidReqVO(
        @NotBlank(message = "作废原因不能为空")
        @Size(max = 100, message = "作废原因不能超过 100 字")
        String reason) {
}
