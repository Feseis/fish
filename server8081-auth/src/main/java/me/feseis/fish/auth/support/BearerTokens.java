package me.feseis.fish.auth.support;

import me.feseis.fish.contract.AuthHeaders;

/**
 * 从 Authorization 头解析 Bearer 令牌原值；缺失或格式不符返回 null。
 */
public final class BearerTokens {

    private BearerTokens() {
    }

    public static String resolve(String authorization) {
        if (authorization == null || !authorization.startsWith(AuthHeaders.BEARER_PREFIX)) {
            return null;
        }
        return authorization.substring(AuthHeaders.BEARER_PREFIX.length());
    }
}
