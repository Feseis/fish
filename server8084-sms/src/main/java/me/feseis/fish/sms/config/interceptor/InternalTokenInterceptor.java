package me.feseis.fish.sms.config.interceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.sms.config.properties.SmsProperties;
import me.feseis.fish.sms.exp.BizException;
import me.feseis.fish.sms.exp.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 短信内部接口共享令牌校验。配置为空时一律拒绝，避免空令牌绕过。
 */
@Component
@RequiredArgsConstructor
public class InternalTokenInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Internal-Token";

    private final SmsProperties properties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader(HEADER);
        String expected = properties.internalToken();
        if (token == null || expected == null || expected.isBlank()
                || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8))) {
            throw BizException.of(ErrorCode.INTERNAL_TOKEN_INVALID);
        }
        return true;
    }
}
