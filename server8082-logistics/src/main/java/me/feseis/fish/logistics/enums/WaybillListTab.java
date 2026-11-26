package me.feseis.fish.logistics.enums;

import java.util.List;
import java.util.Locale;

import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;

/**
 * 订单页分类：把用户可见的 tab 映射成状态、支付与业务分支条件。
 * 正向分类只看 biz_status=0 且 exception_status=0；售后看 biz 已取消/退回或异常。
 */
public enum WaybillListTab {

    ALL(null, null, false, null),
    UNPAID(List.of(1), List.of(0), true, "normal"),
    PICKUP(List.of(1), List.of(1, 2), false, "normal"),
    SHIPPING(List.of(2, 3, 4, 10), null, false, "normal"),
    COMPLETED(List.of(5), null, false, "normal"),
    AFTER_SALE(null, null, false, "afterSale"),
    OTHER(null, null, false, "other");

    private final List<Integer> statuses;
    private final List<Integer> payStatuses;
    private final boolean ownerOnly;
    private final String mode;

    WaybillListTab(List<Integer> statuses, List<Integer> payStatuses,
                   boolean ownerOnly, String mode) {
        this.statuses = statuses;
        this.payStatuses = payStatuses;
        this.ownerOnly = ownerOnly;
        this.mode = mode;
    }

    public static WaybillListTab from(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        String key = value.trim().toLowerCase(Locale.ROOT).replace("_", "");
        for (WaybillListTab tab : values()) {
            if (tab.name().toLowerCase(Locale.ROOT).replace("_", "").equals(key)) {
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

    /** normal 只显示正向；afterSale 显示已取消/退回/异常；other 为历史兜底。 */
    public String mode() {
        return this.mode;
    }
}
