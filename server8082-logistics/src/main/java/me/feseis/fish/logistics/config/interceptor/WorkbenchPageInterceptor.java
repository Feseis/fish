package me.feseis.fish.logistics.config.interceptor;

import java.io.IOException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.WorkbenchConstants;
import me.feseis.fish.logistics.service.workbench.WorkbenchSessionService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理台静态页鉴权：直接访问 /workbench/*.html 也必须带有效会话，否则回登录页。
 * 只拦页面，不拦 /logistics/workbench/** 接口。
 */
@Component
@RequiredArgsConstructor
public class WorkbenchPageInterceptor implements HandlerInterceptor {

    private static final String LOGIN_PAGE = "/workbench/login.html";
    public static final String ATTR_AUTHORIZED = "workbenchPageAuthorized";

    private final WorkbenchSessionService sessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 页面控制器校验后会 forward 到同一路径，避免重复调用 auth
        if (Boolean.TRUE.equals(request.getAttribute(ATTR_AUTHORIZED))) {
            return true;
        }
        if (sessionService.hasSession(findRefreshToken(request), response)) {
            request.setAttribute(ATTR_AUTHORIZED, Boolean.TRUE);
            return true;
        }
        response.sendRedirect(LOGIN_PAGE);
        return false;
    }

    private static String findRefreshToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (WorkbenchConstants.REFRESH_COOKIE.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
