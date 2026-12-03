package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.OffsetDateTime;

/**
 * 工作台登录出参。refresh 令牌只走 HttpOnly Cookie，不出现在响应体。
 */
public record WorkbenchLoginRespVO(
        String accessToken,
        OffsetDateTime accessExpiresAt,
        String phone,
        String realName
) {
}
