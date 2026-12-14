package com.feseis.fish.logistics.model;

/**
 * 智能下单候选。field 为 sender / receiver / category；地址候选带 poiId，类别候选带 categoryId。
 */
public final class AiOption {

    private final String field;
    private final String poiId;
    private final Integer categoryId;
    private final String label;
    private final String address;

    public AiOption(String field, String poiId, Integer categoryId, String label, String address) {
        this.field = field;
        this.poiId = poiId;
        this.categoryId = categoryId;
        this.label = label;
        this.address = address;
    }

    public String getField() {
        return this.field;
    }

    public String getPoiId() {
        return this.poiId;
    }

    public Integer getCategoryId() {
        return this.categoryId;
    }

    public String getLabel() {
        return this.label;
    }

    public String getAddress() {
        return this.address;
    }
}
