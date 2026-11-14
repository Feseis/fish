package me.feseis.fish.auth.vo.refresh;

import java.time.OffsetDateTime;

/**
 * 续期出参。响应体只回新的短期令牌；refresh 已过期而被顺延时，
 * 服务端通过 Set-Cookie 重发同一个 refresh 令牌，不轮换。
 */
public record RefreshRespVO(
        String accessToken,
        OffsetDateTime accessExpiresAt
) {
    @Override
    public String toString() {
        return "RefreshRespVO[accessToken=***, accessExpiresAt=" + accessExpiresAt + "]";
    }
}
