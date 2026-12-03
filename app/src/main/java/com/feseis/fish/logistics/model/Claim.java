package com.feseis.fish.logistics.model;

/**
 * 理赔单视图。
 */
public final class Claim {

    private final String claimId;
    private final String claimNo;
    private final String waybillId;
    private final String waybillNo;
    private final int claimType;
    private final double lossAmount;
    private final double approvedAmount;
    private final int status;
    private final String auditRemark;
    private final String createdAt;

    public Claim(String claimId, String claimNo, String waybillId, String waybillNo,
                 int claimType, double lossAmount, double approvedAmount, int status,
                 String auditRemark, String createdAt) {
        this.claimId = claimId;
        this.claimNo = claimNo;
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.claimType = claimType;
        this.lossAmount = lossAmount;
        this.approvedAmount = approvedAmount;
        this.status = status;
        this.auditRemark = auditRemark;
        this.createdAt = createdAt;
    }

    public String getClaimId() {
        return this.claimId;
    }

    public String getClaimNo() {
        return this.claimNo;
    }

    public String getWaybillId() {
        return this.waybillId;
    }

    public String getWaybillNo() {
        return this.waybillNo;
    }

    public int getClaimType() {
        return this.claimType;
    }

    public double getLossAmount() {
        return this.lossAmount;
    }

    public double getApprovedAmount() {
        return this.approvedAmount;
    }

    public int getStatus() {
        return this.status;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }
}
