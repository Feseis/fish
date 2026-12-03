package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;

/**
 * 新增运费规则请求。校验在 service 内统一抛 BizException。
 */
public record PriceRuleCreateReqVO(
        Integer freightRelationId,
        BigDecimal firstWeight,
        BigDecimal firstPrice,
        BigDecimal extraUnit,
        BigDecimal extraPrice
) {
}
