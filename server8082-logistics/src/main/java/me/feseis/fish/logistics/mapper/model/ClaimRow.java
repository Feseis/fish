package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 理赔单读写行。
 */
@Data
public class ClaimRow {
    private String claimId;
    private String claimNo;
    private String waybillId;
    private String waybillNo;
    private String waybillInsuranceId;
    private String authAccountId;
    private String applicantName;
    private Integer source;
    private Integer claimType;
    private BigDecimal lossAmount;
    private String claimReason;
    private String evidencePaths;
    private BigDecimal coverageAmount;
    private BigDecimal approvedAmount;
    private Integer status;
    private String auditOperatorName;
    private LocalDateTime auditedAt;
    private String auditRemark;
    private String payoutNo;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
