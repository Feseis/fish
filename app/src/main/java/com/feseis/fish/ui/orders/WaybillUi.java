package com.feseis.fish.ui.orders;

import android.content.Context;

import com.feseis.fish.R;
import com.feseis.fish.logistics.model.WaybillAddress;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 运单展示的公共格式化。
 */
public final class WaybillUi {

    private WaybillUi() {
    }

    public static String payText(Context context, int payStatus) {
        switch (payStatus) {
            case 0:
                return context.getString(R.string.waybill_pay_pending);
            case 1:
                return context.getString(R.string.waybill_pay_paid);
            case 2:
                return context.getString(R.string.waybill_pay_not_required);
            default:
                return "";
        }
    }

    public static String money(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        return "¥" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** 后端时间形如 2026-11-13T10:00:00，展示到分钟。 */
    public static String formatTime(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String value = raw.length() > 16 ? raw.substring(0, 16) : raw;
        return value.replace('T', ' ');
    }

    public static String cityOf(WaybillAddress address) {
        return address == null ? "" : address.getCity();
    }
}
