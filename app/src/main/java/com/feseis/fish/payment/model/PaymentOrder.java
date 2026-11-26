package com.feseis.fish.payment.model;

/**
 * 支付单。字段与 payment-server 的 PaymentRespVO 对应。
 */
public final class PaymentOrder {

    private final String paymentId;
    private final String paymentNo;
    private final double amount;
    private final int payChannel;
    private final int status;
    private final String expireAt;
    private final String qrCode;

    public PaymentOrder(String paymentId, String paymentNo, double amount, int payChannel,
                        int status, String expireAt, String qrCode) {
        this.paymentId = paymentId;
        this.paymentNo = paymentNo;
        this.amount = amount;
        this.payChannel = payChannel;
        this.status = status;
        this.expireAt = expireAt;
        this.qrCode = qrCode;
    }

    public String getPaymentId() {
        return this.paymentId;
    }

    public String getPaymentNo() {
        return this.paymentNo;
    }

    public double getAmount() {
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
}
