package me.feseis.fish.payment.mapper.model;

import java.math.BigDecimal;

import lombok.Data;

/** 待退款回查任务行：退款单 + 支付单号与业务键。 */
@Data
public class RefundTaskRow {
    private String refundId;
    private String paymentId;
    private String refundNo;
    private BigDecimal amount;
    private String paymentNo;
    private Integer bizType;
    private String bizId;
    private Integer retryCount;
}
