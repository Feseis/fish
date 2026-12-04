package me.feseis.fish.auth.exp;

import org.springframework.http.HttpStatus;

/**
 * 业务错误码。name() 即返回给前端的 code，需与 auth_login_log.fail_reason 保持同一套词表。
 */
public enum ErrorCode {

    PWD_WRONG(HttpStatus.UNAUTHORIZED, "手机号或密码错误"),
    SMS_WRONG(HttpStatus.UNAUTHORIZED, "验证码错误"),
    SMS_EXPIRED(HttpStatus.UNAUTHORIZED, "验证码已过期"),
    NO_ACCOUNT(HttpStatus.UNAUTHORIZED, "账号不存在"),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "账号不存在"),
    FROZEN(HttpStatus.FORBIDDEN, "账号已冻结"),
    CLOSED(HttpStatus.FORBIDDEN, "账号已注销"),
    PHONE_EXISTS(HttpStatus.CONFLICT, "手机号已注册"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "登录已失效"),
    INVALID_PARAM(HttpStatus.BAD_REQUEST, "参数校验失败"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "请求方法不支持"),
    PAYLOAD_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "上传文件过大"),
    INTERNAL_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "内部令牌无效"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "请求过于频繁"),
    PHONE_UNREGISTERED(HttpStatus.UNPROCESSABLE_ENTITY, "手机号未在短信沙盒登记"),
    SMS_SEND_FAILED(HttpStatus.BAD_GATEWAY, "验证码发送失败"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "资源不存在"),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR, "系统内部错误");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public String code() {
        return name();
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
