package me.feseis.fish.auth.support;

/**
 * 日志与响应中的手机号脱敏，保留前 3 后 4。
 */
public final class LogMask {

    private LogMask() {
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
