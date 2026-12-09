package com.feseis.fish.logistics.model;

import java.math.BigDecimal;

/**
 * 运单列表与详情共用模型，字段对应 WaybillDetailRespVO。
 */
public final class Waybill {

    private final String waybillId;
    private final String waybillNo;
    private final int status;
    private final String statusName;
    private final int bizStatus;
    private final int exceptionStatus;
    private final int exceptionReasonId;
    private final int routeDirection;
    private final int payMethod;
    private final int payStatus;
    private final WaybillAddress sender;
    private final WaybillAddress receiver;
    private final String itemName;
    private final double itemWeight;
    private final String insuranceProductName;
    private final BigDecimal insuranceCoverageAmount;
    private final BigDecimal insurancePremiumAmount;
    private final int insuranceStatus;
    private final BigDecimal freightAmount;
    private final BigDecimal totalAmount;
    private final String remark;
    private final String createdAt;
    private final String pickupCode;
    /** 收件码，后端未下发时为空串。 */
    private final String receiverCode;
    private final boolean cancelPending;
    private final boolean owner;
    private final boolean payable;
    private final boolean claimable;
    private final int claimCoverageSource;
    private final BigDecimal claimCoverageLimit;

    public Waybill(String waybillId, String waybillNo, int status, String statusName,
                   int bizStatus, int exceptionStatus, int exceptionReasonId, int routeDirection,
                   int payMethod, int payStatus, WaybillAddress sender, WaybillAddress receiver,
                   String itemName, double itemWeight,
                   String insuranceProductName, BigDecimal insuranceCoverageAmount,
                   BigDecimal insurancePremiumAmount, int insuranceStatus,
                   BigDecimal freightAmount, BigDecimal totalAmount,
                   String remark, String createdAt, String pickupCode, String receiverCode,
                   boolean cancelPending, boolean owner, boolean payable,
                   boolean claimable, int claimCoverageSource, BigDecimal claimCoverageLimit) {
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.status = status;
        this.statusName = statusName;
        this.bizStatus = bizStatus;
        this.exceptionStatus = exceptionStatus;
        this.exceptionReasonId = exceptionReasonId;
        this.routeDirection = routeDirection;
        this.payMethod = payMethod;
        this.payStatus = payStatus;
        this.sender = sender;
        this.receiver = receiver;
        this.itemName = itemName;
        this.itemWeight = itemWeight;
        this.insuranceProductName = insuranceProductName;
        this.insuranceCoverageAmount = insuranceCoverageAmount;
        this.insurancePremiumAmount = insurancePremiumAmount;
        this.insuranceStatus = insuranceStatus;
        this.freightAmount = freightAmount;
        this.totalAmount = totalAmount;
        this.remark = remark;
        this.createdAt = createdAt;
        this.pickupCode = pickupCode;
        this.receiverCode = receiverCode;
        this.cancelPending = cancelPending;
        this.owner = owner;
        this.payable = payable;
        this.claimable = claimable;
        this.claimCoverageSource = claimCoverageSource;
        this.claimCoverageLimit = claimCoverageLimit;
    }

    public String getWaybillId() {
        return this.waybillId;
    }

    public String getWaybillNo() {
        return this.waybillNo;
    }

    public int getStatus() {
        return this.status;
    }

    public String getStatusName() {
        return this.statusName;
    }

    /** 0正常 1已取消 2退回中 3已退回。 */
    public int getBizStatus() {
        return this.bizStatus;
    }

    /** 0正常 1异常。 */
    public int getExceptionStatus() {
        return this.exceptionStatus;
    }

    /** 5包装破损 10丢失；其他值或 -1 表示无异常原因。 */
    public int getExceptionReasonId() {
        return this.exceptionReasonId;
    }

    /** 1正向 2退回。 */
    public int getRouteDirection() {
        return this.routeDirection;
    }

    /** 1寄付 2到付。 */
    public int getPayMethod() {
        return this.payMethod;
    }

    public int getPayStatus() {
        return this.payStatus;
    }

    public WaybillAddress getSender() {
        return this.sender;
    }

    public WaybillAddress getReceiver() {
        return this.receiver;
    }

    public String getItemName() {
        return this.itemName;
    }

    public double getItemWeight() {
        return this.itemWeight;
    }

    /** 未购买保障时为空串。 */
    public String getInsuranceProductName() {
        return this.insuranceProductName;
    }

    public BigDecimal getInsuranceCoverageAmount() {
        return this.insuranceCoverageAmount;
    }

    public BigDecimal getInsurancePremiumAmount() {
        return this.insurancePremiumAmount;
    }

    /** 保障单状态：1保障中 2已退保 3已理赔；0 表示未购买。 */
    public int getInsuranceStatus() {
        return this.insuranceStatus;
    }

    public BigDecimal getFreightAmount() {
        return this.freightAmount;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public String getPickupCode() {
        return this.pickupCode;
    }

    public String getReceiverCode() {
        return this.receiverCode;
    }

    /** 取消已受理但尚未生效。 */
    public boolean isCancelPending() {
        return this.cancelPending;
    }

    /** 当前账号是否为下单账号；收件人视角为 false。 */
    public boolean isOwner() {
        return this.owner;
    }

    /** 是否仍处于 30 分钟支付窗口内；由后端计算，避免设备时钟偏差。 */
    public boolean isPayable() {
        return this.payable;
    }

    /** 后端判断当前账号是否可申请理赔。 */
    public boolean isClaimable() {
        return this.claimable;
    }

    /** 1 运输保障 / 2 基础承运责任 / 0 不可理赔。 */
    public int getClaimCoverageSource() {
        return this.claimCoverageSource;
    }

    /** 本单赔付上限；不可理赔时为空。 */
    public BigDecimal getClaimCoverageLimit() {
        return this.claimCoverageLimit;
    }
}
