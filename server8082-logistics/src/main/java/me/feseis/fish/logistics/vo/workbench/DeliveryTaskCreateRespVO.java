package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

/**
 * 按当前候选自动生成派送任务的结果。
 */
public record DeliveryTaskCreateRespVO(
        String siteCode,
        List<Result> results
) {

    public record Result(
            String deliveryTaskId,
            String deliveryTaskNo,
            String courierName,
            int itemCount,
            boolean success,
            String message
    ) {
    }
}
