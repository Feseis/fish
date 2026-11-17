package com.feseis.fish.logistics.model;

/**
 * 交接单清单条目；loadedAt 非空表示已装车。
 */
public final class HandoverItem {

    private final String waybillId;
    private final String waybillNo;
    private final String loadedAt;

    public HandoverItem(String waybillId, String waybillNo, String loadedAt) {
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.loadedAt = loadedAt;
    }

    public String getWaybillId() {
        return this.waybillId;
    }

    public String getWaybillNo() {
        return this.waybillNo;
    }

    public String getLoadedAt() {
        return this.loadedAt;
    }

    public boolean isLoaded() {
        return this.loadedAt != null && !this.loadedAt.isEmpty();
    }
}
