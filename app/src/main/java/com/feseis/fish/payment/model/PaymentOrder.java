package com.feseis.fish.payment.model;

import java.math.BigDecimal;

/**
 * 支付单。字段与 payment-server 的 PaymentRespVO 对应。
 */
public final class PaymentOrder {

    private final String paymentId;
    private final String paymentNo;
    private final BigDecimal amount;
    private final int payChannel;
    private final int status;
    private final String expireAt;
    private final String qrCode;
    private final boolean payable;

    public PaymentOrder(String paymentId, String paymentNo, BigDecimal amount, int payChannel,
                        int status, String expireAt, String qrCode, boolean payable) {
        this.paymentId = paymentId;
        this.paymentNo = paymentNo;
        this.amount = amount;
        this.payChannel = payChannel;
        this.status = status;
        this.expireAt = expireAt;
        this.qrCode = qrCode;
        this.payable = payable;
    }

    public String getPaymentId() {
        return this.paymentId;
    }

    public String getPaymentNo() {
        return this.paymentNo;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public int getPayChannel() {
        return this.payChannel;
    }

    public int getStatus() {
        return this.status;
    }

    public String getExpireAt() {
        return this.expireAt;
    }

    /** 支付宝二维码内容；模拟渠道为空。 */
    public String getQrCode() {
        return this.qrCode;
    }

    /** 后端判定的可支付窗口；30 分钟后为 false。 */
    public boolean isPayable() {
        return this.payable;
    }
}
