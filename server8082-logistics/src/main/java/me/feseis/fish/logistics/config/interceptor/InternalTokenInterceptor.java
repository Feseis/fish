package me.feseis.fish.logistics.config.interceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.properties.LogisticsProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 内部接口共享令牌校验。服务间调用必须携带 X-Internal-Token，避免任意客户端伪造状态变更。
 */
@Component
@RequiredArgsConstructor
public class InternalTokenInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Internal-Token";

    private final LogisticsProperties properties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String configured = properties.internalToken();
        String provided = request.getHeader(HEADER);
        if (configured == null || configured.isBlank() || provided == null || provided.isBlank()) {
            throw BizException.of(ErrorCode.INTERNAL_TOKEN_INVALID);
        }
        // 定长比较，避免按字符逐位短路带来的时序差异
        boolean matched = MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                configured.getBytes(StandardCharsets.UTF_8));
        if (!matched) {
            throw BizException.of(ErrorCode.INTERNAL_TOKEN_INVALID);
        }
        return true;
    }
}
