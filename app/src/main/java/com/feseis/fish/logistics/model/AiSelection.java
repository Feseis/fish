package com.feseis.fish.logistics.model;

/**
 * 用户对候选的提交。
 */
public final class AiSelection {

    private final String field;
    private final String poiId;
    private final Integer categoryId;

    public AiSelection(String field, String poiId, Integer categoryId) {
        this.field = field;
        this.poiId = poiId;
        this.categoryId = categoryId;
    }

    public static AiSelection poi(String field, String poiId) {
        return new AiSelection(field, poiId, null);
    }

    public static AiSelection category(int categoryId) {
        return new AiSelection("category", null, categoryId);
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
}
