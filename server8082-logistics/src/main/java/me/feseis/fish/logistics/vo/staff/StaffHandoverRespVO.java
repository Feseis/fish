package me.feseis.fish.logistics.vo.staff;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 司机视角的交接单。列表不返回明细，详情返回清单。
 */
public record StaffHandoverRespVO(
        String handoverId,
        String handoverNo,
        String lineCode,
        String fromSiteId,
        String fromSiteName,
        String toSiteId,
        String toSiteName,
        Integer status,
        String statusName,
        Integer direction,
        String vehiclePlate,
        String driverName,
        LocalDateTime departedAt,
        LocalDateTime arrivedAt,
        Integer totalItems,
        Integer loadedItems,
        List<Item> items
) {

    public record Item(
            String waybillId,
            String waybillNo,
            LocalDateTime loadedAt
    ) {
    }
}
