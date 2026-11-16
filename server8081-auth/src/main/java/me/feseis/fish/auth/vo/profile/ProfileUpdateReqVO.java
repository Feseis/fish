package me.feseis.fish.auth.vo.profile;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 账号资料编辑。字段为空表示清空；手机号与头像不在编辑范围。
 */
public record ProfileUpdateReqVO(

        @Size(max = 32, message = "真实姓名不得超过 32 位")
        String realName,

        @Size(max = 32, message = "昵称不得超过 32 位")
        String nickname,

        @Min(value = 1, message = "性别只能是 1 男或 2 女")
        @Max(value = 2, message = "性别只能是 1 男或 2 女")
        Integer gender,

        LocalDate birthday,

        @Email(message = "邮箱格式不正确")
        @Size(max = 64, message = "邮箱不得超过 64 位")
        String email
) {
}
