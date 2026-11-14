package me.feseis.fish.auth.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.bo.login.LoginOutcome;
import me.feseis.fish.auth.bo.refresh.RefreshOutcome;
import me.feseis.fish.auth.vo.login.LoginRespVO;
import me.feseis.fish.auth.vo.refresh.RefreshRespVO;
import me.feseis.fish.auth.vo.verify.VerifyRespVO;
import me.feseis.fish.auth.config.properties.AuthProperties;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.AccountMapper;
import me.feseis.fish.auth.mapper.LoginLogMapper;
import me.feseis.fish.auth.mapper.SessionMapper;
import me.feseis.fish.auth.mapper.model.PasswordRow;
import me.feseis.fish.auth.mapper.model.SessionRow;
import me.feseis.fish.auth.service.TokenService.SessionView;
import org.springframework.stereotype.Service;

/**
 * 会话签发与生命周期。密码登录、验证码登录、注册后自动登录共用同一套签发逻辑，
 * loginType 由调用方区分；续期与登出在此收口。
 */
@Service
@RequiredArgsConstructor
public class SessionService {

    private static final int RESULT_SUCCESS = 1;
    private static final int ACCOUNT_NORMAL = 1;
    private static final int SESSION_ACTIVE = 1;
    private static final int SESSION_LOGGED_OUT = 2;
    private static final int SESSION_KICKED = 3;
    private static final int SESSION_EXPIRED = 4;
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final SessionMapper sessionMapper;
    private final AccountMapper accountMapper;
    private final LoginLogMapper loginLogMapper;
    private final TokenService tokenService;
    private final AuthProperties props;

    public LoginOutcome issue(String accountId, String phone, int pwdVersion,
                              List<Integer> roles, String loginType, String clientIp) {
        String sessionId = UUID.randomUUID().toString();
        String refreshToken = tokenService.randomToken();
        String accessToken = tokenService.randomToken();
        Duration refreshTtl = props.token().refreshTtl();
        Duration accessTtl = props.token().accessTtl();
        LocalDateTime now = LocalDateTime.now();

        sessionMapper.insert(sessionId, accountId, tokenService.sha256Hex(refreshToken),
                pwdVersion, now, now.plus(refreshTtl));

        tokenService.storeAccess(accessToken, new SessionView(sessionId, accountId, pwdVersion), accessTtl);

        loginLogMapper.insert(accountId, phone, RESULT_SUCCESS, null, sessionId, clientIp);

        OffsetDateTime accessExpiresAt = now.plus(accessTtl).atZone(ZONE).toOffsetDateTime();
        LoginRespVO body = new LoginRespVO(accountId, mask(phone), roles, accessToken, accessExpiresAt);
        return new LoginOutcome(body, refreshToken, refreshTtl);
    }

    /**
     * 续期：refresh 未过期时只签发新 access；refresh 已过期但 access 仍有效时，
     * 顺延 refresh 过期时间 7 天（不轮换 refresh 令牌），让活跃用户不必 7 天强制重登。
     */
    public RefreshOutcome refresh(String refreshToken, String accessToken) {
        LocalDateTime now = LocalDateTime.now();
        SessionRow session = null;
        boolean renewRefresh = false;

        if (refreshToken != null && !refreshToken.isBlank()) {
            session = sessionMapper.findByRefreshHash(tokenService.sha256Hex(refreshToken)).orElse(null);
            if (session != null) {
                if (session.getStatus() != SESSION_ACTIVE) {
                    throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
                }
                if (session.getExpireAt().isAfter(now)) {
                    // 常规续期：refresh 仍在有效期内
                    renewRefresh = false;
                } else {
                    // 过期续期：必须凭同一会话的有效 access 才能顺延
                    requireSameSession(session, accessToken);
                    renewRefresh = true;
                }
            }
        }
        if (session == null) {
            // refresh 缺失或无效：只有 access 仍有效且其会话的 refresh 已过期时才允许顺延
            session = sessionByExpiredAccess(accessToken, now);
            renewRefresh = true;
        }

        int pwdVersion = requireActiveAccount(session, now);
        Duration accessTtl = props.token().accessTtl();
        String newAccessToken = tokenService.randomToken();
        tokenService.storeAccess(newAccessToken,
                new SessionView(session.getSessionId(), session.getAccountId(), pwdVersion), accessTtl);

        if (renewRefresh) {
            sessionMapper.extend(session.getSessionId(),
                    now.plus(props.token().refreshTtl()), now);
        } else {
            sessionMapper.touch(session.getSessionId(), now);
        }

        OffsetDateTime accessExpiresAt = now.plus(accessTtl).atZone(ZONE).toOffsetDateTime();
        RefreshRespVO body = new RefreshRespVO(newAccessToken, accessExpiresAt);
        return new RefreshOutcome(body, renewRefresh ? refreshToken : null, props.token().refreshTtl());
    }

    /** 校验 access 与会话属于同一会话；不一致一律按过期处理。 */
    private void requireSameSession(SessionRow session, String accessToken) {
        SessionView view = tokenService.validate(accessToken)
                .orElseThrow(() -> AuthException.of(ErrorCode.TOKEN_EXPIRED));
        if (!session.getSessionId().equals(view.sessionId())) {
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
    }

    /** access 有效且绑定的会话仍活跃、且 refresh 已过期时返回该会话，否则 401。 */
    private SessionRow sessionByExpiredAccess(String accessToken, LocalDateTime now) {
        SessionView view = tokenService.validate(accessToken)
                .orElseThrow(() -> AuthException.of(ErrorCode.TOKEN_EXPIRED));
        SessionRow session = sessionMapper.findBySessionId(view.sessionId())
                .orElseThrow(() -> AuthException.of(ErrorCode.TOKEN_EXPIRED));
        if (session.getStatus() != SESSION_ACTIVE || session.getExpireAt().isAfter(now)) {
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
        return session;
    }

    /** 账号状态与密码版本校验，返回当前密码版本。 */
    private int requireActiveAccount(SessionRow session, LocalDateTime now) {
        int accountStatus = accountMapper.findStatus(session.getAccountId())
                .orElseThrow(() -> AuthException.of(ErrorCode.TOKEN_EXPIRED));
        if (accountStatus == 2 || accountStatus == 3) {
            sessionMapper.close(session.getSessionId(), SESSION_KICKED, now);
            throw AuthException.of(accountStatus == 2 ? ErrorCode.FROZEN : ErrorCode.CLOSED);
        }
        if (accountStatus != ACCOUNT_NORMAL) {
            sessionMapper.close(session.getSessionId(), SESSION_KICKED, now);
            throw AuthException.of(ErrorCode.FROZEN);
        }

        int pwdVersion = accountMapper.findPassword(session.getAccountId())
                .map(PasswordRow::getPwdVersion)
                .orElseThrow(() -> AuthException.of(ErrorCode.INTERNAL, "账号缺少密码记录"));
        if (pwdVersion != session.getPwdVersion()) {
            sessionMapper.close(session.getSessionId(), SESSION_EXPIRED, now);
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
        return pwdVersion;
    }

    /** 校验短期令牌，供下游服务换取身份。只读 Redis 与角色表，不复核账号状态与密码版本。 */
    public VerifyRespVO verify(String accessToken) {
        SessionView view = tokenService.validate(accessToken)
                .orElseThrow(() -> AuthException.of(ErrorCode.TOKEN_EXPIRED));
        List<Integer> roles = accountMapper.findRoleIds(view.accountId());
        return new VerifyRespVO(view.sessionId(), view.accountId(), roles);
    }

    /** 登出：结束会话并吊销本次携带的短期令牌，重复调用无副作用。 */
    public void logout(String refreshToken, String accessToken) {
        LocalDateTime now = LocalDateTime.now();
        if (refreshToken != null && !refreshToken.isBlank()) {
            sessionMapper.findByRefreshHash(tokenService.sha256Hex(refreshToken))
                    .filter(s -> s.getStatus() == SESSION_ACTIVE)
                    .ifPresent(s -> sessionMapper.close(s.getSessionId(), SESSION_LOGGED_OUT, now));
        }
        tokenService.revoke(accessToken);
    }

    /**
     * 定时任务入口：refresh 过期后再保留一个 access 有效期作为续期宽限期，
     * 避免 refresh 刚过期 60 秒就被落成 4过期、导致“access 仍有效却无法续期”。
     */
    public int closeExpiredSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minus(props.token().accessTtl());
        return sessionMapper.closeExpired(SESSION_EXPIRED, cutoff);
    }

    private static String mask(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
