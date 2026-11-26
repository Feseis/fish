package com.feseis.fish.logistics.model;

/**
 * 取消结果：pending=true 表示已受理，包裹到下一站入站时再生效。
 */
public final class WaybillCancelResult {

    private final boolean pending;
    private final int status;

    public WaybillCancelResult(boolean pending, int status) {
        this.pending = pending;
        this.status = status;
    }

    public boolean isPending() {
        return this.pending;
    }

    public int getStatus() {
        return this.status;
    }
}
