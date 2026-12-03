package me.feseis.fish.payment.api.dto;

import java.math.BigDecimal;

/**
 * 理赔赔付入参。
 */
public record ClaimPayoutReqDTO(
        String claimId,
        String claimNo,
        String waybillId,
        BigDecimal amount
) {
}
