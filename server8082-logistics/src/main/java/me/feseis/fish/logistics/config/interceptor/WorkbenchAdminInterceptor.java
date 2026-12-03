package me.feseis.fish.logistics.config.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.api.dto.VerifyRespDTO;
import me.feseis.fish.contract.AuthHeaders;
import me.feseis.fish.logistics.client.AuthClient;
import me.feseis.fish.logistics.config.properties.WorkbenchProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 工作台管理端鉴权：令牌交给 auth 校验，再按手机号白名单判定平台管理员。
 */
@Component
@RequiredArgsConstructor
public class WorkbenchAdminInterceptor implements HandlerInterceptor {

    public static final String ATTR_ACCOUNT_ID = "workbenchAccountId";
    public static final String ATTR_PHONE = "workbenchPhone";
    public static final String ATTR_NAME = "workbenchName";

    private final AuthClient authClient;
    private final WorkbenchProperties properties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authorization = request.getHeader(AuthHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(AuthHeaders.BEARER_PREFIX)) {
            throw BizException.of(ErrorCode.UNAUTHORIZED);
        }
        VerifyRespDTO verified = authClient.verify(
                authorization.substring(AuthHeaders.BEARER_PREFIX.length()));
        if (!properties.isAdmin(verified.phone())) {
            throw BizException.of(ErrorCode.ADMIN_FORBIDDEN);
        }
        request.setAttribute(ATTR_ACCOUNT_ID, verified.accountId());
        request.setAttribute(ATTR_PHONE, verified.phone() == null ? "" : verified.phone());
        request.setAttribute(ATTR_NAME, verified.realName() == null ? "" : verified.realName());
        return true;
    }
}
