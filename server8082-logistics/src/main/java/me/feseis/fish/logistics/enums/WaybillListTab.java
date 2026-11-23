package me.feseis.fish.logistics.enums;

import java.util.List;
import java.util.Locale;

import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;

/**
 * 订单页分类：把用户可见的 tab 映射成运单状态与支付状态条件。
 * 六个分类覆盖 status 1~10，且互不重叠。
 */
public enum WaybillListTab {

    ALL(null, null, false),
    UNPAID(List.of(1), List.of(0), true),
    PICKUP(List.of(1), List.of(1, 2), false),
    SHIPPING(List.of(2, 3, 4, 10), null, false),
    COMPLETED(List.of(5), null, false),
    OTHER(List.of(6, 7, 8, 9), null, false);

    private final List<Integer> statuses;
    private final List<Integer> payStatuses;
    private final boolean ownerOnly;

    WaybillListTab(List<Integer> statuses, List<Integer> payStatuses, boolean ownerOnly) {
        this.statuses = statuses;
        this.payStatuses = payStatuses;
        this.ownerOnly = ownerOnly;
    }

    public static WaybillListTab from(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        String key = value.trim().toLowerCase(Locale.ROOT);
        for (WaybillListTab tab : values()) {
            if (tab.name().toLowerCase(Locale.ROOT).equals(key)) {
                return tab;
            }
        }
        throw BizException.of(ErrorCode.INVALID_PARAM, "未知的订单分类");
    }

    public List<Integer> statuses() {
        return this.statuses;
    }

    public List<Integer> payStatuses() {
        return this.payStatuses;
    }

    public boolean ownerOnly() {
        return this.ownerOnly;
    }
}
