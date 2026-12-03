package me.feseis.fish.payment.api.dto;

import java.time.LocalDateTime;

/**
 * 理赔赔付结果。status：1待打款 2已打款 3失败。
 */
public record ClaimPayoutRespDTO(
        String payoutId,
        String payoutNo,
        Integer status,
        LocalDateTime paidAt,
        String failReason
) {
}
