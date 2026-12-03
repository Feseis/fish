package me.feseis.fish.payment.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentPayoutRow {
    private String payoutId;
    private String payoutNo;
    private String claimId;
    private String claimNo;
    private String waybillId;
    private String paymentId;
    private BigDecimal amount;
    private Integer payChannel;
    private Integer status;
    private String channelTradeNo;
    private String failReason;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
