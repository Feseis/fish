package me.feseis.fish.logistics.vo.handover;

import java.time.LocalDateTime;
import java.util.List;

public record HandoverRespVO(
        String handoverId,
        String handoverNo,
        String transportLineId,
        Integer direction,
        String fromSiteId,
        String toSiteId,
        String vehiclePlate,
        String driverName,
        LocalDateTime departedAt,
        LocalDateTime arrivedAt,
        Integer status,
        List<Item> items
) {

    /** 清单条目；loadedAt 为空表示待装车。 */
    public record Item(
            String waybillId,
            String waybillNo,
            LocalDateTime loadedAt
    ) {
    }
}
