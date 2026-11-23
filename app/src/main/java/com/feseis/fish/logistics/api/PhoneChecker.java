package com.feseis.fish.logistics.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.model.AuthError;

import java.util.regex.Pattern;

/**
 * 手机号短信可达性校验，供任何带手机号输入的业务复用。
 *
 * <p>先做本地格式判断，格式通过后查询号码是否在短信沙盒登记。
 * 未登记归为 {@link AuthError#PHONE_UNREGISTERED}，查询失败原样透传；
 * 回调成功表示「格式正确且可收短信」，失败直接展示 error.message。
 */
public final class PhoneChecker {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final String FORMAT_INVALID_MESSAGE = "请输入正确的手机号";
    private static final String UNREGISTERED_MESSAGE = "该手机号暂未开通短信通知，收件人可能收不到签收短信";

    private PhoneChecker() {
    }

    public static boolean isValidFormat(String phone) {
        return PHONE_PATTERN.matcher(phone == null ? "" : phone.trim()).matches();
    }

    public static void check(LogisticsApi api, String phone, ApiCallback<Void> callback) {
        String normalized = phone == null ? "" : phone.trim();
        if (!isValidFormat(normalized)) {
            callback.onResult(ApiResult.<Void>failure(
                    new AuthError(AuthError.INVALID_PARAM, FORMAT_INVALID_MESSAGE)));
            return;
        }
        api.checkPhoneRegistered(normalized, result -> {
            if (!result.isSuccess()) {
                callback.onResult(ApiResult.<Void>failure(result.getError()));
                return;
            }
            if (!Boolean.TRUE.equals(result.getData())) {
                callback.onResult(ApiResult.<Void>failure(
                        new AuthError(AuthError.PHONE_UNREGISTERED, UNREGISTERED_MESSAGE)));
                return;
            }
            callback.onResult(ApiResult.<Void>success(null));
        });
    }
}
