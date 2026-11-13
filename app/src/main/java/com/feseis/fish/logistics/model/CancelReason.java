package com.feseis.fish.logistics.model;

/**
 * 取消原因字典项。
 */
public final class CancelReason {

    private final int cancelReasonId;
    private final String reasonName;

    public CancelReason(int cancelReasonId, String reasonName) {
        this.cancelReasonId = cancelReasonId;
        this.reasonName = reasonName;
    }

    public int getCancelReasonId() {
        return this.cancelReasonId;
    }

    public String getReasonName() {
        return this.reasonName;
    }
}
