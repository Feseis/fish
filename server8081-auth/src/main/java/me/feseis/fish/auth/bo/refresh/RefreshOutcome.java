package me.feseis.fish.auth.bo.refresh;

import java.time.Duration;

import me.feseis.fish.auth.vo.refresh.RefreshRespVO;

/**
 * 续期结果。续期令牌过期而 access 仍有效时，服务端会顺延 refresh 过期时间，
 * 并需要把原 refresh 令牌重新写入 Cookie，客户端才会保留新的 7 天有效期。
 */
public record RefreshOutcome(RefreshRespVO response, String refreshToken, Duration refreshTtl) {
}
