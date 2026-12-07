package com.feseis.fish.logistics.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 派送任务，对应接口契约 DeliveryTask。
 * status：0 待派送，1 派送中，2 已完成，3 已作废。
 */
public final class DeliveryTask {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_DELIVERING = 1;
    public static final int STATUS_COMPLETED = 2;
    public static final int STATUS_CANCELLED = 3;

    private final String deliveryTaskId;
    private final String deliveryTaskNo;
    private final String siteCode;
    private final String courierStaffId;
    private final String courierName;
    private final String courierPhone;
    private final String areaSummary;
    private final String createdAt;
    private final List<DeliveryTaskItem> items;

    private int status;
    private String statusName;
    private int totalItems;
    private int signedItems;
    private int failedItems;
    private String startedAt;
    private String completedAt;

    public DeliveryTask(String deliveryTaskId, String deliveryTaskNo, String siteCode,
                        String courierStaffId, String courierName, String courierPhone,
                        String areaSummary,
                        int status, String statusName, int totalItems, int signedItems,
                        int failedItems, String createdAt, String startedAt, String completedAt,
                        List<DeliveryTaskItem> items) {
        this.deliveryTaskId = deliveryTaskId;
        this.deliveryTaskNo = deliveryTaskNo;
        this.siteCode = siteCode;
        this.courierStaffId = courierStaffId;
        this.courierName = courierName;
        this.courierPhone = courierPhone;
        this.areaSummary = areaSummary;
        this.createdAt = createdAt;
        this.items = items == null ? new ArrayList<>() : items;
        this.status = status;
        this.statusName = statusName;
        this.totalItems = totalItems;
        this.signedItems = signedItems;
        this.failedItems = failedItems;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public String getDeliveryTaskId() {
        return this.deliveryTaskId;
    }

    public String getDeliveryTaskNo() {
        return this.deliveryTaskNo;
    }

    public String getSiteCode() {
        return this.siteCode;
    }

    public String getCourierStaffId() {
        return this.courierStaffId;
    }

    public String getCourierName() {
        return this.courierName;
    }

    public String getCourierPhone() {
        return this.courierPhone;
    }

    public String getAreaSummary() {
        return this.areaSummary;
    }

    public int getStatus() {
        return this.status;
    }

    public String getStatusName() {
        return this.statusName;
    }

    public int getTotalItems() {
        return this.totalItems;
    }

    public int getSignedItems() {
        return this.signedItems;
    }

    public int getFailedItems() {
        return this.failedItems;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public String getStartedAt() {
        return this.startedAt;
    }

    public String getCompletedAt() {
        return this.completedAt;
    }

    public List<DeliveryTaskItem> getItems() {
        return this.items;
    }

    public void setStatus(int status, String statusName) {
        this.status = status;
        this.statusName = statusName;
    }

    public void setStartedAt(String startedAt) {
        this.startedAt = startedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }

    /** 按清单结果重算票数，操作后局部刷新使用。 */
    public void recomputeProgress() {
        int signed = 0;
        int failed = 0;
        for (DeliveryTaskItem item : this.items) {
            if (item.isSigned()) {
                signed++;
            } else if (item.isFailed()) {
                failed++;
            }
        }
        this.totalItems = this.items.size();
        this.signedItems = signed;
        this.failedItems = failed;
    }
}
