package com.feseis.fish.logistics.model;

/**
 * 一键派送结果：签收成功数、失败数与是否已完成。
 */
public final class BatchDeliveryResult {

    private final int signed;
    private final int skipped;
    private final int failed;
    private final boolean completed;

    public BatchDeliveryResult(int signed, int skipped, int failed, boolean completed) {
        this.signed = signed;
        this.skipped = skipped;
        this.failed = failed;
        this.completed = completed;
    }

    public int getSigned() {
        return this.signed;
    }

    public int getSkipped() {
        return this.skipped;
    }

    public int getFailed() {
        return this.failed;
    }

    public boolean isCompleted() {
        return this.completed;
    }
}
