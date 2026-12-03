package com.feseis.fish.auth.model;

/**
 * 对应后端 RefreshRespVO；响应体只含新的短期令牌，轮换后的 refresh 由 Set-Cookie 下发。
 */
public final class RefreshResult {

    private final String accessToken;
    private final String accessExpiresAt;

    public RefreshResult(String accessToken, String accessExpiresAt) {
        this.accessToken = accessToken;
        this.accessExpiresAt = accessExpiresAt;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public String getAccessExpiresAt() {
        return this.accessExpiresAt;
    }
}
