package me.feseis.fish.logistics.vo.waybill;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import me.feseis.fish.logistics.vo.insurance.WaybillInsuranceVO;

/**
 * 运单详情，寄收件为下单时的快照。
 */
public record WaybillDetailRespVO(
        String waybillId,
        String waybillNo,
        Integer status,
        String statusName,
        String transportStatusName,
        Integer bizStatus,
        String bizStatusName,
        Integer exceptionStatus,
        Integer exceptionReasonId,
        Integer routeDirection,
        Integer payStatus,
        AddressView sender,
        AddressView receiver,
        String itemName,
        Integer itemCategoryId,
        BigDecimal itemWeight,
        WaybillInsuranceVO insurance,
        BigDecimal freightAmount,
        BigDecimal totalAmount,
        Integer payMethod,
        String remark,
        LocalDateTime pickedAt,
        LocalDateTime deliveredAt,
        LocalDateTime createdAt,
        String pickupCode,
        String receiverCode,
        boolean cancelPending,
        boolean owner,
        boolean payable,
        boolean claimable,
        Integer claimCoverageSource,
        BigDecimal claimCoverageLimit
) {

    public record AddressView(
            String name,
            String phone,
            String adcode,
            String province,
            String city,
            String district,
            String detailAddr,
            String poiName,
            BigDecimal lng,
            BigDecimal lat
    ) {
    }
}
