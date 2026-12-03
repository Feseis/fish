package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端运单监管列表行。
 */
public record WorkbenchWaybillItemVO(
        String waybillId,
        String waybillNo,
        String senderName,
        String senderPhone,
        String receiverName,
        String receiverPhone,
        String receiverCity,
        String receiverDistrict,
        Integer status,
        Integer bizStatus,
        Integer exceptionStatus,
        Integer payStatus,
        String currentSiteCode,
        String currentSiteName,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
}
