package com.feseis.fish.logistics.model;

/**
 * 运单列表与详情共用模型，字段对应 WaybillDetailRespVO。
 */
public final class Waybill {

    private final String waybillId;
    private final String waybillNo;
    private final int status;
    private final String statusName;
    private final int payStatus;
    private final WaybillAddress sender;
    private final WaybillAddress receiver;
    private final String itemName;
    private final double itemWeight;
    private final double declaredValue;
    private final double freightAmount;
    private final double insuredFee;
    private final double totalAmount;
    private final String remark;
    private final String createdAt;
    private final String pickupCode;
    private final boolean owner;

    public Waybill(String waybillId, String waybillNo, int status, String statusName,
                   int payStatus, WaybillAddress sender, WaybillAddress receiver,
                   String itemName, double itemWeight, double declaredValue,
                   double freightAmount, double insuredFee, double totalAmount,
                   String remark, String createdAt, String pickupCode, boolean owner) {
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.status = status;
        this.statusName = statusName;
        this.payStatus = payStatus;
        this.sender = sender;
        this.receiver = receiver;
        this.itemName = itemName;
        this.itemWeight = itemWeight;
        this.declaredValue = declaredValue;
        this.freightAmount = freightAmount;
        this.insuredFee = insuredFee;
        this.totalAmount = totalAmount;
        this.remark = remark;
        this.createdAt = createdAt;
        this.pickupCode = pickupCode;
        this.owner = owner;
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

    public double getDeclaredValue() {
        return this.declaredValue;
    }

    public double getFreightAmount() {
        return this.freightAmount;
    }

    public double getInsuredFee() {
        return this.insuredFee;
    }

    public double getTotalAmount() {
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

    /** 当前账号是否为下单账号；收件人视角为 false。 */
    public boolean isOwner() {
        return this.owner;
    }
}
