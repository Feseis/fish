package me.feseis.fish.logistics.vo.claim;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 理赔单视图。
 */
public record ClaimVO(
        String claimId,
        String claimNo,
        String waybillId,
        String waybillNo,
        String applicantName,
        Integer source,
        Integer claimType,
        BigDecimal lossAmount,
        String claimReason,
        String evidencePaths,
        BigDecimal coverageAmount,
        Integer coverageSource,
        BigDecimal approvedAmount,
        Integer status,
        String auditOperatorName,
        LocalDateTime auditedAt,
        String auditRemark,
        String payoutNo,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
