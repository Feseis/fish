package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 理赔单视图。
 */
public final class Claim {

    private final String claimId;
    private final String claimNo;
    private final String waybillId;
    private final String waybillNo;
    private final String applicantName;
    private final int source;
    private final int claimType;
    private final BigDecimal lossAmount;
    private final String claimReason;
    private final String evidencePaths;
    private final BigDecimal coverageAmount;
    private final int coverageSource;
    private final BigDecimal approvedAmount;
    private final int status;
    private final String auditOperatorName;
    private final String auditedAt;
    private final String auditRemark;
    private final String payoutNo;
    private final String paidAt;
    private final String createdAt;

    public Claim(String claimId, String claimNo, String waybillId, String waybillNo,
                 String applicantName, int source, int claimType, BigDecimal lossAmount,
                 String claimReason, String evidencePaths, BigDecimal coverageAmount,
                 int coverageSource, BigDecimal approvedAmount, int status,
                 String auditOperatorName, String auditedAt, String auditRemark,
                 String payoutNo, String paidAt, String createdAt) {
        this.claimId = claimId;
        this.claimNo = claimNo;
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.applicantName = applicantName;
        this.source = source;
        this.claimType = claimType;
        this.lossAmount = lossAmount;
        this.claimReason = claimReason;
        this.evidencePaths = evidencePaths;
        this.coverageAmount = coverageAmount;
        this.coverageSource = coverageSource;
        this.approvedAmount = approvedAmount;
        this.status = status;
        this.auditOperatorName = auditOperatorName;
        this.auditedAt = auditedAt;
        this.auditRemark = auditRemark;
        this.payoutNo = payoutNo;
        this.paidAt = paidAt;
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

    public String getApplicantName() {
        return this.applicantName;
    }

    /** 申请来源，同申请人视角的渠道标识。 */
    public int getSource() {
        return this.source;
    }

    public int getClaimType() {
        return this.claimType;
    }

    public BigDecimal getLossAmount() {
        return this.lossAmount;
    }

    public String getClaimReason() {
        return this.claimReason;
    }

    public String getEvidencePaths() {
        return this.evidencePaths;
    }

    public BigDecimal getCoverageAmount() {
        return this.coverageAmount;
    }

    /** 1运输保障 2基础承运责任。 */
    public int getCoverageSource() {
        return this.coverageSource;
    }

    public BigDecimal getApprovedAmount() {
        return this.approvedAmount;
    }

    public int getStatus() {
        return this.status;
    }

    public String getAuditOperatorName() {
        return this.auditOperatorName;
    }

    public String getAuditedAt() {
        return this.auditedAt;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public String getPayoutNo() {
        return this.payoutNo;
    }

    public String getPaidAt() {
        return this.paidAt;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }
}
