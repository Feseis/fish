package me.feseis.fish.logistics.vo.claim;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端代录理赔预检：按运单号返回运单摘要与可理赔资格。
 * coverageSource：1 运输保障 / 2 基础承运责任 / 0 暂不可理赔。
 */
public record ClaimPrecheckRespVO(
        String waybillId,
        String waybillNo,
        String senderName,
        String receiverName,
        Integer status,
        Integer bizStatus,
        Integer exceptionStatus,
        Integer exceptionReasonId,
        Integer payStatus,
        boolean insured,
        Integer coverageSource,
        BigDecimal coverageLimit,
        List<Integer> allowedClaimTypes,
        boolean eligible,
        String message
) {
}
