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
import me.feseis.fish.auth.support.AccountStatus;
import me.feseis.fish.auth.support.LogMask;
import org.springframework.stereotype.Service;

/**
 * 会话签发与生命周期。密码登录、验证码登录、注册后自动登录共用同一套签发逻辑，
 * loginType 由调用方区分；续期与登出在此收口。
 */
@Service
@RequiredArgsConstructor
public class SessionService {

    private static final int RESULT_SUCCESS = 1;
    private static final int SESSION_ACTIVE = 1;
    private static final int SESSION_LOGGED_OUT = 2;
    private static final int SESSION_KICKED = 3;
    private static final int SESSION_EXPIRED = 4;
    private static final Duration SESSION_ABSOLUTE_TTL = Duration.ofDays(30);
    private static final Duration ROTATE_GRACE = Duration.ofSeconds(60);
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
        LocalDateTime absoluteExpireAt = now.plus(SESSION_ABSOLUTE_TTL);
        LocalDateTime refreshExpireAt = earlier(now.plus(refreshTtl), absoluteExpireAt);

        sessionMapper.insert(sessionId, accountId, tokenService.sha256Hex(refreshToken),
                pwdVersion, now, refreshExpireAt, absoluteExpireAt);

        tokenService.storeAccess(accessToken, new SessionView(sessionId, accountId, pwdVersion), accessTtl);

        loginLogMapper.insert(accountId, phone, loginType, RESULT_SUCCESS, null, sessionId, clientIp);

        OffsetDateTime accessExpiresAt = now.plus(accessTtl).atZone(ZONE).toOffsetDateTime();
        LoginRespVO body = new LoginRespVO(accountId, LogMask.maskPhone(phone), roles,
                accessToken, accessExpiresAt);
        return new LoginOutcome(body, refreshToken, Duration.between(now, refreshExpireAt));
    }

    /**
     * 续期：refresh 未过期时签发新 access 并轮换 refresh；refresh 已过期但 access 仍有效时，
     * 同样凭 access 换新令牌。refresh 过期时间顺延，但任何情况下都不得越过会话绝对上限（登录后 30 天）。
     * 旧 refresh 哈希在宽限期（60 秒）内仍可定位到会话，随后失效。
     */
    public RefreshOutcome refresh(String refreshToken, String accessToken) {
        LocalDateTime now = LocalDateTime.now();
        SessionRow session = null;
        String oldRefreshHash = null;
        // 命中库中当前 refresh 哈希才算“当前令牌”；宽限期旧令牌只允许换新一次
        boolean currentRefresh = false;
        boolean viaGrace = false;

        if (refreshToken != null && !refreshToken.isBlank()) {
            oldRefreshHash = tokenService.sha256Hex(refreshToken);
            RefreshLookup lookup = findByRefreshOrGrace(refreshToken, oldRefreshHash);
            if (lookup != null) {
                session = lookup.session();
                currentRefresh = lookup.current();
                viaGrace = !lookup.current();
            }
        }
        if (session == null) {
            // refresh 缺失或无效：只有 access 仍有效且其会话的 refresh 已过期时才允许顺延
            session = sessionByExpiredAccess(accessToken, now);
            oldRefreshHash = session.getRefreshHash();
        }
        if (session.getStatus() != SESSION_ACTIVE) {
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
        if (!session.getExpireAt().isAfter(now)) {
            // refresh 已过期：必须凭同一会话的有效 access 才能顺延并重新发令牌
            requireSameSession(session, accessToken);
        }
        if (!session.getAbsoluteExpireAt().isAfter(now)) {
            sessionMapper.close(session.getSessionId(), SESSION_EXPIRED, now);
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }

        int pwdVersion = requireActiveAccount(session, now);
        Duration accessTtl = props.token().accessTtl();
        String newAccessToken = tokenService.randomToken();

        String newRefreshToken = tokenService.randomToken();
        LocalDateTime refreshExpireAt = earlier(now.plus(props.token().refreshTtl()),
                session.getAbsoluteExpireAt());
        int rotated = viaGrace
                ? sessionMapper.rotateActive(session.getSessionId(),
                tokenService.sha256Hex(newRefreshToken), refreshExpireAt, now)
                : sessionMapper.rotate(session.getSessionId(), oldRefreshHash,
                tokenService.sha256Hex(newRefreshToken), refreshExpireAt, now);
        if (rotated != 1) {
            // 旧 refresh 已被替换或会话已失活，本次不签发任何新令牌
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
        if (currentRefresh) {
            tokenService.graceRefresh(refreshToken, session.getSessionId(), ROTATE_GRACE);
        }
        tokenService.storeAccess(newAccessToken,
                new SessionView(session.getSessionId(), session.getAccountId(), pwdVersion), accessTtl);

        OffsetDateTime accessExpiresAt = now.plus(accessTtl).atZone(ZONE).toOffsetDateTime();
        RefreshRespVO body = new RefreshRespVO(newAccessToken, accessExpiresAt);
        return new RefreshOutcome(body, newRefreshToken, Duration.between(now, refreshExpireAt));
    }

    /**
     * 先按当前 refresh 哈希查会话（current=true）；未命中再看 60 秒宽限期内的旧令牌（current=false），
     * 宽限键取出即删除，旧令牌最多换新一次且不会延长宽限。
     */
    private RefreshLookup findByRefreshOrGrace(String refreshToken, String refreshHash) {
        SessionRow current = sessionMapper.findByRefreshHash(refreshHash).orElse(null);
        if (current != null) {
            return new RefreshLookup(current, true);
        }
        return tokenService.takeSessionIdByGrace(refreshToken)
                .flatMap(sessionMapper::findBySessionId)
                .map(session -> new RefreshLookup(session, false))
                .orElse(null);
    }

    private record RefreshLookup(SessionRow session, boolean current) {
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
        if (accountStatus == AccountStatus.FROZEN || accountStatus == AccountStatus.CLOSED) {
            sessionMapper.close(session.getSessionId(), SESSION_KICKED, now);
            throw AuthException.of(accountStatus == AccountStatus.FROZEN
                    ? ErrorCode.FROZEN : ErrorCode.CLOSED);
        }
        if (accountStatus != AccountStatus.NORMAL) {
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
            String sessionId = sessionMapper.findByRefreshHash(tokenService.sha256Hex(refreshToken))
                    .filter(s -> s.getStatus() == SESSION_ACTIVE)
                    .map(SessionRow::getSessionId)
                    .orElse(null);
            if (sessionId == null) {
                // 轮换后 60 秒内持旧 refresh 登出：宽限键取出即删，并关闭对应会话
                sessionId = tokenService.takeSessionIdByGrace(refreshToken).orElse(null);
            }
            if (sessionId != null) {
                sessionMapper.close(sessionId, SESSION_LOGGED_OUT, now);
            }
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

    private static LocalDateTime earlier(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b) ? a : b;
    }
}
