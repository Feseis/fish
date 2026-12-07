package me.feseis.fish.logistics.vo.staff;

/**
 * 员工工作摘要：待揽收、派送任务、待退回签收、进行中交接单。
 */
public record WorkSummaryRespVO(
        int pickupCount,
        int deliveryTaskCount,
        int returnSignCount,
        int activeHandoverCount
) {
}
