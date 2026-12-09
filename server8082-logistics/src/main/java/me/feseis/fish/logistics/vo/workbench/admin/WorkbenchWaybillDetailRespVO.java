package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import me.feseis.fish.logistics.vo.claim.ClaimVO;
import me.feseis.fish.logistics.vo.insurance.WaybillInsuranceVO;

/**
 * 管理端运单详情：寄收件、物品、金额与当前网点快照。
 */
public record WorkbenchWaybillDetailRespVO(
        String waybillId,
        String waybillNo,
        String pickupCode,
        String receiverCode,
        Integer status,
        Integer bizStatus,
        Integer exceptionStatus,
        Integer routeDirection,
        Integer payStatus,
        String senderName,
        String senderPhone,
        String senderProvince,
        String senderCity,
        String senderDistrict,
        String senderDetailAddr,
        String senderPoiName,
        String receiverName,
        String receiverPhone,
        String receiverProvince,
        String receiverCity,
        String receiverDistrict,
        String receiverDetailAddr,
        String receiverPoiName,
        String itemName,
        Integer itemCategoryId,
        BigDecimal itemWeight,
        WaybillInsuranceVO insurance,
        ClaimVO claim,
        BigDecimal freightAmount,
        BigDecimal totalAmount,
        Integer payMethod,
        String remark,
        String currentSiteCode,
        String currentSiteName,
        LocalDateTime pickedAt,
        LocalDateTime deliveredAt,
        Integer signType,
        String signName,
        String signPhone,
        LocalDateTime createdAt
) {
}
