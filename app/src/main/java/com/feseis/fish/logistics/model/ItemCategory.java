package com.feseis.fish.logistics.model;

/**
 * 物品类别字典项，来自 logistics 的 item_category。
 */
public final class ItemCategory {

    private final int itemCategoryId;
    private final String categoryName;

    public ItemCategory(int itemCategoryId, String categoryName) {
        this.itemCategoryId = itemCategoryId;
        this.categoryName = categoryName;
    }

    public int getItemCategoryId() {
        return this.itemCategoryId;
    }

    public String getCategoryName() {
        return this.categoryName;
    }
}
