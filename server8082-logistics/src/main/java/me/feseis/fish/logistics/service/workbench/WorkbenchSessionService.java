package me.feseis.fish.logistics.service.workbench;

import java.time.Duration;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.api.dto.VerifyRespDTO;
import me.feseis.fish.logistics.client.AuthClient;
import me.feseis.fish.logistics.config.WorkbenchConstants;
import me.feseis.fish.logistics.config.properties.WorkbenchProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLoginReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLoginRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchTokenRespVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

/**
 * 工作台会话：登录后校验手机号白名单，refresh 令牌由本服务重新种 Cookie。
 */
@Service
@RequiredArgsConstructor
public class WorkbenchSessionService {

    private static final Duration REFRESH_TTL = Duration.ofDays(7);

    private final AuthClient authClient;
    private final WorkbenchProperties properties;
    private final WorkbenchAuditService auditService;

    public WorkbenchLoginRespVO login(WorkbenchLoginReqVO req, HttpServletResponse response) {
        AuthClient.LoginResult auth = authClient.login(req.phone(), req.password());
        VerifyRespDTO verified = authClient.verify(auth.accessToken());
        if (!properties.isAdmin(verified.phone())) {
            auditService.record(req.phone(), verified.realName(), "LOGIN_DENIED",
                    "SESSION", verified.accountId(), "非管理员账号尝试登录工作台");
            throw BizException.of(ErrorCode.ADMIN_FORBIDDEN);
        }
        writeRefreshCookie(response, auth.refreshToken());
        auditService.record(verified.phone(), verified.realName(), "LOGIN",
                "SESSION", verified.accountId(), null);
        return new WorkbenchLoginRespVO(auth.accessToken(), auth.accessExpiresAt(),
                verified.phone(), verified.realName());
    }

    public WorkbenchTokenRespVO refresh(String refreshToken, String accessToken,
                                        HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw BizException.of(ErrorCode.UNAUTHORIZED);
        }
        AuthClient.RefreshResult refreshed = authClient.refresh(refreshToken, accessToken);
        VerifyRespDTO verified = authClient.verify(refreshed.accessToken());
        if (!properties.isAdmin(verified.phone())) {
            throw BizException.of(ErrorCode.ADMIN_FORBIDDEN);
        }
        writeRefreshCookie(response, refreshed.refreshToken());
        return new WorkbenchTokenRespVO(refreshed.accessToken(), refreshed.accessExpiresAt());
    }

    /**
     * 页面级会话校验：无 Cookie、续期失败或非管理员都视为未登录。
     * 仅供页面跳转判定，不抛业务异常。
     */
    public boolean hasSession(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return false;
        }
        try {
            AuthClient.RefreshResult refreshed = authClient.refresh(refreshToken, null);
            boolean admin = properties.isAdmin(authClient.verify(refreshed.accessToken()).phone());
            if (admin) {
                // 轮换后的 refresh 必须写回，否则页面下一次导航会因旧令牌失效被踢回登录页
                writeRefreshCookie(response, refreshed.refreshToken());
            }
            return admin;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public void logout(String refreshToken, String accessToken, String phone, String name,
                       HttpServletResponse response) {
        authClient.logout(refreshToken, accessToken);
        clearRefreshCookie(response);
        auditService.record(phone, name, "LOGOUT", "SESSION", null, null);
    }

    private void writeRefreshCookie(HttpServletResponse response, String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        ResponseCookie cookie = ResponseCookie.from(WorkbenchConstants.REFRESH_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite("Lax")
                .path(WorkbenchConstants.COOKIE_PATH)
                .maxAge(REFRESH_TTL)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(WorkbenchConstants.REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite("Lax")
                .path(WorkbenchConstants.COOKIE_PATH)
                .maxAge(Duration.ZERO)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
