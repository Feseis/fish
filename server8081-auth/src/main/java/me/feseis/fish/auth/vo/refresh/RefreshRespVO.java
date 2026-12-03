package me.feseis.fish.auth.vo.refresh;

import java.time.OffsetDateTime;

/**
 * 续期出参。响应体只回新的短期令牌；每次续期都会轮换 refresh 令牌，
 * 新令牌通过 Set-Cookie 下发（旧令牌在 60 秒宽限期后失效）。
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
