package me.feseis.fish.payment.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * payment_outbox 读写行。字段与列一一对应。
 */
@Data
public class PaymentOutboxRow {
    private Long paymentOutboxId;
    private Integer targetService;
    private Integer eventType;
    private Integer bizType;
    private String bizId;
    private String paymentId;
    private String refundId;
    private Integer status;
    private Integer retryCount;
    private LocalDateTime nextRetryAt;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
