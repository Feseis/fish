package com.feseis.fish.core.api;

import org.json.JSONObject;

import java.math.BigDecimal;

/**
 * JSON 取值兜底：后端把空串写成 null 时，界面不应显示字面量 "null"。
 */
public final class Json {

    private Json() {
    }

    /** 缺键、JSON null 与字符串 "null" 统一为空串。 */
    public static String text(JSONObject json, String key) {
        if (json == null) {
            return "";
        }
        String value = json.optString(key, "");
        return "null".equals(value) ? "" : value;
    }

    /** 金额按十进制解析，缺键或脏数据按 0 处理。 */
    public static BigDecimal decimal(JSONObject json, String key) {
        if (json == null) {
            return BigDecimal.ZERO;
        }
        String raw = json.optString(key, "");
        if (raw.isEmpty() || "null".equals(raw)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
