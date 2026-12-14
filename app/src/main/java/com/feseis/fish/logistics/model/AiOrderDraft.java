package com.feseis.fish.logistics.model;

/**
 * 智能下单草稿，随每轮对话回传后端重新校验。
 */
public final class AiOrderDraft {

    private final AiAddressDraft sender;
    private final AiAddressDraft receiver;
    private final String itemName;
    private final Integer categoryId;
    private final String categoryName;
    private final Double weightKg;
    private final String remark;

    public AiOrderDraft(AiAddressDraft sender, AiAddressDraft receiver, String itemName,
                        Integer categoryId, String categoryName, Double weightKg, String remark) {
        this.sender = sender;
        this.receiver = receiver;
        this.itemName = itemName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.weightKg = weightKg;
        this.remark = remark;
    }

    public AiAddressDraft getSender() {
        return this.sender;
    }

    public AiAddressDraft getReceiver() {
        return this.receiver;
    }

    public String getItemName() {
        return this.itemName;
    }

    public Integer getCategoryId() {
        return this.categoryId;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Double getWeightKg() {
        return this.weightKg;
    }

    public String getRemark() {
        return this.remark;
    }
}
