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
    private final String siteCode;
    private final String siteName;

    public WaybillTrace(int actionId, String actionName, int statusAfter,
                        String operatorName, String occurredAt,
                        String siteCode, String siteName) {
        this.actionId = actionId;
        this.actionName = actionName;
        this.statusAfter = statusAfter;
        this.operatorName = operatorName;
        this.occurredAt = occurredAt;
        this.siteCode = siteCode;
        this.siteName = siteName;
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

    public String getSiteCode() {
        return this.siteCode;
    }

    public String getSiteName() {
        return this.siteName;
    }
}
