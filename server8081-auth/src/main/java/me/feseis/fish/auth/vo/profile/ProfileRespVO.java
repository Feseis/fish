package me.feseis.fish.auth.vo.profile;

import java.time.LocalDate;

/**
 * 当前账号资料。手机号脱敏返回；未填写的字段为 null。
 */
public record ProfileRespVO(
        String accountId,
        String phone,
        String realName,
        String nickname,
        String avatarUrl,
        Integer gender,
        LocalDate birthday,
        String email
) {
}
