package me.feseis.fish.logistics.controller;

import me.feseis.fish.logistics.config.WorkbenchConstants;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 网点工作台页面入口：对外使用无 .html 后缀的地址，内部转发到静态页。
 * 页面会话由 WorkbenchPageInterceptor 统一校验，这里只做转发。
 */
@Controller
public class WorkbenchPageController {

    private static final String LOGIN_REDIRECT = "redirect:/workbench/login";

    @GetMapping("/workbench")
    public String root() {
        return "redirect:/workbench/";
    }

    @GetMapping("/workbench/")
    public String overview(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/index.html");
    }

    @GetMapping("/workbench/login")
    public String login() {
        return "forward:/workbench/login.html";
    }

    @GetMapping("/workbench/operation")
    public String operation(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/operation.html");
    }

    @GetMapping("/workbench/handovers")
    public String handovers(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/handovers.html");
    }

    @GetMapping("/workbench/tools")
    public String tools(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/tools.html");
    }

    @GetMapping("/workbench/accounts")
    public String accounts(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/accounts.html");
    }

    @GetMapping("/workbench/staff")
    public String staff(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/staff.html");
    }

    @GetMapping("/workbench/vehicles")
    public String vehicles(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/vehicles.html");
    }

    @GetMapping("/workbench/lines")
    public String lines(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/lines.html");
    }

    @GetMapping("/workbench/pricing")
    public String pricing(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/pricing.html");
    }

    @GetMapping("/workbench/insurance")
    public String insurance(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/insurance.html");
    }

    @GetMapping("/workbench/dicts")
    public String dicts(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/dicts.html");
    }

    @GetMapping("/workbench/waybills")
    public String waybills(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/waybills.html");
    }

    @GetMapping("/workbench/claims")
    public String claims(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/claims.html");
    }

    @GetMapping("/workbench/audit")
    public String audit(
            @CookieValue(name = WorkbenchConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        return page(refreshToken, "/workbench/audit.html");
    }

    private String page(String refreshToken, String target) {
        return "forward:" + target;
    }
}
