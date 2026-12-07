package me.feseis.fish.logistics.vo.workbench;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 网点暂存运单：按下一跳线路分组，已封单票带交接单号，无线路票单独列出。
 */
public record SiteStoredWaybillsRespVO(
        String siteCode,
        String siteName,
        List<Group> groups,
        List<Waybill> deliveryWaybills,
        List<Unrouted> unrouted
) {

    public record Group(
            String transportLineId,
            String lineCode,
            Integer direction,
            String toSiteId,
            String toSiteCode,
            String toSiteName,
            List<String> resourceSiteIds,
            List<Waybill> waybills
    ) {
    }

    public record Waybill(
            String waybillId,
            String waybillNo,
            String senderName,
            String senderCity,
            String senderDistrict,
            String senderDetailAddr,
            String receiverCity,
            String receiverDistrict,
            String itemName,
            BigDecimal itemWeight,
            Integer status,
            Integer bizStatus,
            LocalDateTime createdAt,
            String handoverId,
            String handoverNo,
            LocalDateTime loadedAt
    ) {
    }

    public record Unrouted(
            String waybillId,
            String waybillNo,
            String senderName,
            LocalDateTime createdAt
    ) {
    }
}
