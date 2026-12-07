package com.feseis.fish.logistics.model;

import java.util.List;

/**
 * 一键揽收结果：本网点成功与失败明细。
 */
public final class BatchPickupResult {

    private final String siteCode;
    private final String siteName;
    private final int pickedCount;
    private final int failedCount;
    private final List<Item> picked;
    private final List<Failure> failures;

    public BatchPickupResult(String siteCode, String siteName, int pickedCount, int failedCount,
                             List<Item> picked, List<Failure> failures) {
        this.siteCode = siteCode;
        this.siteName = siteName;
        this.pickedCount = pickedCount;
        this.failedCount = failedCount;
        this.picked = picked;
        this.failures = failures;
    }

    public String getSiteCode() {
        return this.siteCode;
    }

    public String getSiteName() {
        return this.siteName;
    }

    public int getPickedCount() {
        return this.pickedCount;
    }

    public int getFailedCount() {
        return this.failedCount;
    }

    public List<Item> getPicked() {
        return this.picked;
    }

    public List<Failure> getFailures() {
        return this.failures;
    }

    public static final class Item {

        private final String waybillId;
        private final String waybillNo;
        private final int status;

        public Item(String waybillId, String waybillNo, int status) {
            this.waybillId = waybillId;
            this.waybillNo = waybillNo;
            this.status = status;
        }

        public String getWaybillId() {
            return this.waybillId;
        }

        public String getWaybillNo() {
            return this.waybillNo;
        }

        public int getStatus() {
            return this.status;
        }
    }

    public static final class Failure {

        private final String waybillNo;
        private final String message;

        public Failure(String waybillNo, String message) {
            this.waybillNo = waybillNo;
            this.message = message;
        }

        public String getWaybillNo() {
            return this.waybillNo;
        }

        public String getMessage() {
            return this.message;
        }
    }
}
