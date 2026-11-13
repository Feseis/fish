package com.feseis.fish.logistics.model;

import java.io.Serializable;

/**
 * 下单请求快照。寄收地址与物品信息在确认下单时固定下来。
 */
public final class WaybillDraft implements Serializable {

    private final UserAddress sender;
    private final UserAddress receiver;
    private final String itemName;
    private final Integer itemCategoryId;
    private final double itemWeight;
    private final double declaredValue;
    private final int payMethod;
    private final int payChannel;
    private final String remark;

    public WaybillDraft(UserAddress sender, UserAddress receiver, String itemName,
                        Integer itemCategoryId, double itemWeight, double declaredValue,
                        int payMethod, int payChannel, String remark) {
        this.sender = sender;
        this.receiver = receiver;
        this.itemName = itemName;
        this.itemCategoryId = itemCategoryId;
        this.itemWeight = itemWeight;
        this.declaredValue = declaredValue;
        this.payMethod = payMethod;
        this.payChannel = payChannel;
        this.remark = remark;
    }

    public UserAddress getSender() {
        return this.sender;
    }

    public UserAddress getReceiver() {
        return this.receiver;
    }

    public String getItemName() {
        return this.itemName;
    }

    public Integer getItemCategoryId() {
        return this.itemCategoryId;
    }

    public double getItemWeight() {
        return this.itemWeight;
    }

    public double getDeclaredValue() {
        return this.declaredValue;
    }

    public int getPayMethod() {
        return this.payMethod;
    }

    public int getPayChannel() {
        return this.payChannel;
    }

    public String getRemark() {
        return this.remark;
    }
}
