package com.feseis.fish.logistics.model;

/**
 * 派送任务清单中的一票运单，对应接口契约 DeliveryTaskItem。
 * result 为 null 表示待处理。
 */
public final class DeliveryTaskItem {

    public static final int RESULT_SIGNED = 1;
    public static final int RESULT_FAILED = 2;
    public static final int RESULT_SKIPPED = 3;

    public static final int ITEM_TYPE_FORWARD = 1;
    public static final int ITEM_TYPE_RETURN = 2;

    private final String waybillId;
    private final String waybillNo;
    private final int sortNo;
    private final String receiverName;
    private final String receiverPhone;
    private final String receiverAddress;
    private final String itemName;
    private final double itemWeight;
    private final Integer payMethod;
    private final int itemType;
    private final boolean requiresReceiverCode;
    private Integer result;
    private String resultName;
    private String finishedAt;

    public DeliveryTaskItem(String waybillId, String waybillNo, int sortNo,
                            String receiverName, String receiverPhone, String receiverAddress,
                            String itemName, double itemWeight, Integer payMethod,
                            int itemType, boolean requiresReceiverCode,
                            Integer result, String resultName, String finishedAt) {
        this.waybillId = waybillId;
        this.waybillNo = waybillNo;
        this.sortNo = sortNo;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.receiverAddress = receiverAddress;
        this.itemName = itemName;
        this.itemWeight = itemWeight;
        this.payMethod = payMethod;
        this.itemType = itemType == ITEM_TYPE_RETURN ? ITEM_TYPE_RETURN : ITEM_TYPE_FORWARD;
        this.requiresReceiverCode = requiresReceiverCode;
        this.result = result;
        this.resultName = resultName;
        this.finishedAt = finishedAt;
    }

    public String getWaybillId() {
        return this.waybillId;
    }

    public String getWaybillNo() {
        return this.waybillNo;
    }

    public int getSortNo() {
        return this.sortNo;
    }

    public String getReceiverName() {
        return this.receiverName;
    }

    public String getReceiverPhone() {
        return this.receiverPhone;
    }

    public String getReceiverAddress() {
        return this.receiverAddress;
    }

    public String getItemName() {
        return this.itemName;
    }

    public double getItemWeight() {
        return this.itemWeight;
    }

    /** 1 寄付，2 到付；null 视为未知。 */
    public Integer getPayMethod() {
        return this.payMethod;
    }

    /** 1 正向，2 退回；退回项的收件人字段即寄件人（目标人）。 */
    public int getItemType() {
        return this.itemType;
    }

    public boolean isReturn() {
        return this.itemType == ITEM_TYPE_RETURN;
    }

    /** 由后端按“寄付且已生成收件码”判定；到付或历史无码为 false，退回恒为 false。 */
    public boolean requiresReceiverCode() {
        return this.requiresReceiverCode;
    }

    /** null 待处理，1 已签收，2 投递失败。 */
    public Integer getResult() {
        return this.result;
    }

    public String getResultName() {
        return this.resultName;
    }

    public String getFinishedAt() {
        return this.finishedAt;
    }

    public boolean isPending() {
        return this.result == null;
    }

    public boolean isSigned() {
        return this.result != null && this.result == RESULT_SIGNED;
    }

    public boolean isFailed() {
        return this.result != null && this.result == RESULT_FAILED;
    }

    /** 异常/待取消票被跳过，不计入签收与失败。 */
    public boolean isSkipped() {
        return this.result != null && this.result == RESULT_SKIPPED;
    }

    public void markSigned(String finishedAt) {
        this.result = RESULT_SIGNED;
        this.resultName = "已签收";
        this.finishedAt = finishedAt;
    }

    public void markFailed(String finishedAt) {
        this.result = RESULT_FAILED;
        this.resultName = "投递失败";
        this.finishedAt = finishedAt;
    }

    /** 退回签收成功：计入已处理，但结果名称显示“已退回”。 */
    public void markReturned(String finishedAt) {
        this.result = RESULT_SIGNED;
        this.resultName = "已退回";
        this.finishedAt = finishedAt;
    }

    public void markReturnFailed(String finishedAt) {
        this.result = RESULT_FAILED;
        this.resultName = "退回失败";
        this.finishedAt = finishedAt;
    }
}
