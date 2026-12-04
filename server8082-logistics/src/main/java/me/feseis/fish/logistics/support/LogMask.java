package me.feseis.fish.logistics.support;

/**
 * 日志脱敏工具。手机号等 PII 不允许原文落日志。
 */
public final class LogMask {

    private LogMask() {
    }

    /** 手机号保留前 3 后 4，中间固定四位星号；长度不足时整体隐藏。 */
    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return phone;
        }
        String value = phone.trim();
        if (value.length() <= 7) {
            return "****";
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
    }
}
