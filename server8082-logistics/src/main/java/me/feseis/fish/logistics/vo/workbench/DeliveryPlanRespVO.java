package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

/**
 * 派送任务自动规划预览：只读，不落库。
 */
public record DeliveryPlanRespVO(
        String siteCode,
        int totalItems,
        List<Task> tasks
) {

    public record Task(
            String courierStaffId,
            String courierName,
            String areaSummary,
            int itemCount,
            List<Waybill> waybills
    ) {
    }

    public record Waybill(
            String waybillId,
            String waybillNo,
            Integer itemType,
            String receiverDistrict
    ) {
    }
}
