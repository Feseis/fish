package com.feseis.fish.logistics.model;

/**
 * 员工工作摘要，对应接口契约 WorkSummary。
 * 用于工作台模式按钮的真实计数，避免未加载时显示假 0。
 */
public final class WorkSummary {

    private final int pickupCount;
    private final int deliveryTaskCount;
    private final int returnSignCount;
    private final int activeHandoverCount;

    public WorkSummary(int pickupCount, int deliveryTaskCount,
                       int returnSignCount, int activeHandoverCount) {
        this.pickupCount = pickupCount;
        this.deliveryTaskCount = deliveryTaskCount;
        this.returnSignCount = returnSignCount;
        this.activeHandoverCount = activeHandoverCount;
    }

    public int getPickupCount() {
        return this.pickupCount;
    }

    public int getDeliveryTaskCount() {
        return this.deliveryTaskCount;
    }

    public int getReturnSignCount() {
        return this.returnSignCount;
    }

    public int getActiveHandoverCount() {
        return this.activeHandoverCount;
    }
}
