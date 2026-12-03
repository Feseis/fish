package me.feseis.fish.auth.bo.refresh;

import java.time.Duration;

import me.feseis.fish.auth.vo.refresh.RefreshRespVO;

/**
 * 续期结果。每次续期都会轮换 refresh 令牌，由 Controller 写入 Set-Cookie；
 * refreshTtl 为本次 refresh 到期时间减去当前时间，已按会话绝对上限收敛。
 */
public record RefreshOutcome(RefreshRespVO response, String refreshToken, Duration refreshTtl) {
}
