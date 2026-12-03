package me.feseis.fish.logistics.vo.workbench.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 工作台登录入参。
 */
public record WorkbenchLoginReqVO(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @NotBlank(message = "密码不能为空")
        @Size(max = 64, message = "密码长度不得超过 64")
        String password
) {
    @Override
    public String toString() {
        return "WorkbenchLoginReqVO[phone=" + phone + ", password=***]";
    }
}
