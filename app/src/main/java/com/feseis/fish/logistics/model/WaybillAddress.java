package com.feseis.fish.logistics.model;

/**
 * 运单地址快照，下单时的寄收信息。
 */
public final class WaybillAddress {

    private final String name;
    private final String phone;
    private final String province;
    private final String city;
    private final String district;
    private final String detailAddr;
    private final String poiName;

    public WaybillAddress(String name, String phone, String province, String city,
                          String district, String detailAddr, String poiName) {
        this.name = name;
        this.phone = phone;
        this.province = province;
        this.city = city;
        this.district = district;
        this.detailAddr = detailAddr;
        this.poiName = poiName;
    }

    public String getName() {
        return this.name;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getCity() {
        return this.city;
    }

    public String getDistrict() {
        return this.district;
    }

    /** 省市区 + POI + 门牌。 */
    public String fullAddress() {
        StringBuilder builder = new StringBuilder();
        append(builder, this.province);
        append(builder, this.city);
        append(builder, this.district);
        append(builder, this.poiName);
        append(builder, this.detailAddr);
        return builder.toString();
    }

    private static void append(StringBuilder builder, String part) {
        if (part == null || part.isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(' ');
        }
        builder.append(part);
    }
}
