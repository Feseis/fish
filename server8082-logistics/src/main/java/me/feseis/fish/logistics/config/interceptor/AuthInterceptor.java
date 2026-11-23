package me.feseis.fish.logistics.config.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.api.dto.VerifyRespDTO;
import me.feseis.fish.contract.AuthHeaders;
import me.feseis.fish.logistics.client.AuthClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 用户态接口的令牌校验：转发 Bearer 到 auth，换取 accountId 后放入请求属性。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_ACCOUNT_ID = "authAccountId";
    public static final String ATTR_ACCOUNT_PHONE = "authAccountPhone";
    public static final String ATTR_ACCOUNT_NAME = "authAccountName";
    public static final String ATTR_ACCOUNT_NICKNAME = "authAccountNickname";

    private final AuthClient authClient;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authorization = request.getHeader(AuthHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(AuthHeaders.BEARER_PREFIX)) {
            throw BizException.of(ErrorCode.UNAUTHORIZED);
        }
        VerifyRespDTO verified = authClient.verify(
                authorization.substring(AuthHeaders.BEARER_PREFIX.length()));
        request.setAttribute(ATTR_ACCOUNT_ID, verified.accountId());
        request.setAttribute(ATTR_ACCOUNT_PHONE, verified.phone() == null ? "" : verified.phone());
        request.setAttribute(ATTR_ACCOUNT_NAME, verified.realName() == null ? "" : verified.realName());
        request.setAttribute(ATTR_ACCOUNT_NICKNAME,
                verified.nickname() == null ? "" : verified.nickname());
        return true;
    }
}
