package me.feseis.fish.logistics.controller.workbench;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.contract.AuthHeaders;
import me.feseis.fish.logistics.config.WorkbenchConstants;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchSessionService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLoginReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLoginRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchMeRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchTokenRespVO;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台会话入口：登录与续期不要求已登录，其余由拦截器校验。
 */
@RestController
@RequestMapping("/logistics/workbench/session")
@RequiredArgsConstructor
public class WorkbenchSessionController {

    private final WorkbenchSessionService sessionService;

    @PostMapping("/login")
    public WorkbenchLoginRespVO login(@Valid @RequestBody WorkbenchLoginReqVO req,
                                      HttpServletResponse response) {
        return sessionService.login(req, response);
    }

    @PostMapping("/refresh")
    public WorkbenchTokenRespVO refresh(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false) String authorization,
            HttpServletResponse response) {
        String accessToken = authorization != null && authorization.startsWith(AuthHeaders.BEARER_PREFIX)
                ? authorization.substring(AuthHeaders.BEARER_PREFIX.length())
                : null;
        return sessionService.refresh(refreshToken, accessToken, response);
    }

    @PostMapping("/logout")
    public void logout(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestAttribute(name = WorkbenchAdminInterceptor.ATTR_PHONE, required = false) String phone,
            @RequestAttribute(name = WorkbenchAdminInterceptor.ATTR_NAME, required = false) String name,
            HttpServletResponse response) {
        String accessToken = authorization != null && authorization.startsWith(AuthHeaders.BEARER_PREFIX)
                ? authorization.substring(AuthHeaders.BEARER_PREFIX.length())
                : null;
        sessionService.logout(refreshToken, accessToken, phone, name, response);
    }

    @GetMapping("/me")
    public WorkbenchMeRespVO me(
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        return new WorkbenchMeRespVO(phone, name);
    }
}
