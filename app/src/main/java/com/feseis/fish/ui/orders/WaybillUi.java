package com.feseis.fish.ui.orders;

import android.content.Context;

import com.feseis.fish.R;
import com.feseis.fish.logistics.model.WaybillAddress;

import java.util.Locale;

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

    public static String money(double amount) {
        return String.format(Locale.CHINA, "¥%.2f", amount);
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
