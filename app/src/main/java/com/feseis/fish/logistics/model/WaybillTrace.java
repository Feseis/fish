package com.feseis.fish.logistics.model;

/**
 * 运单轨迹条目。
 */
public final class WaybillTrace {

    private final int actionId;
    private final String actionName;
    private final int statusAfter;
    private final String operatorName;
    private final String occurredAt;

    public WaybillTrace(int actionId, String actionName, int statusAfter,
                        String operatorName, String occurredAt) {
        this.actionId = actionId;
        this.actionName = actionName;
        this.statusAfter = statusAfter;
        this.operatorName = operatorName;
        this.occurredAt = occurredAt;
    }

    public int getActionId() {
        return this.actionId;
    }

    public String getActionName() {
        return this.actionName;
    }

    public int getStatusAfter() {
        return this.statusAfter;
    }

    public String getOperatorName() {
        return this.operatorName;
    }

    public String getOccurredAt() {
        return this.occurredAt;
    }
}
