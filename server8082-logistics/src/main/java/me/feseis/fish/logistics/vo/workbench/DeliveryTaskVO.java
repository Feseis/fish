package me.feseis.fish.logistics.vo.workbench;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 派送任务视图，工作台与员工端共用。列表不返回 items。
 */
public record DeliveryTaskVO(
        String deliveryTaskId,
        String deliveryTaskNo,
        String siteCode,
        String courierStaffId,
        String courierName,
        String courierPhone,
        String areaSummary,
        Integer status,
        String statusName,
        Integer totalItems,
        Integer signedItems,
        Integer failedItems,
        LocalDateTime createdAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        List<Item> items
) {

    public record Item(
            String waybillId,
            String waybillNo,
            Integer sortNo,
            Integer itemType,
            String receiverName,
            String receiverPhone,
            String receiverAddress,
            String itemName,
            BigDecimal itemWeight,
            Integer payMethod,
            Boolean requiresReceiverCode,
            Integer result,
            String resultName,
            LocalDateTime finishedAt
    ) {
    }
}
