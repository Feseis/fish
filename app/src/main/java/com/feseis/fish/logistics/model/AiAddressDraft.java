package com.feseis.fish.logistics.model;

/**
 * 智能下单单侧地址草稿。poi 为服务端高德接口验证过的候选点，可为空。
 */
public final class AiAddressDraft {

    private final String contactName;
    private final String contactPhone;
    private final String addressText;
    private final Poi poi;

    public AiAddressDraft(String contactName, String contactPhone, String addressText, Poi poi) {
        this.contactName = contactName;
        this.contactPhone = contactPhone;
        this.addressText = addressText;
        this.poi = poi;
    }

    public String getContactName() {
        return this.contactName;
    }

    public String getContactPhone() {
        return this.contactPhone;
    }

    public String getAddressText() {
        return this.addressText;
    }

    public Poi getPoi() {
        return this.poi;
    }
}
