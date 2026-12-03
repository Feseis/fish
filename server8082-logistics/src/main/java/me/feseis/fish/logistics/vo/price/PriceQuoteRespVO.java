package me.feseis.fish.logistics.vo.price;

import java.math.BigDecimal;

/**
 * 运费试算出参。金额单位元，保留 2 位小数；运输保障单独试算。
 */
public record PriceQuoteRespVO(
        Integer freightRelationId,
        Long priceRuleId,
        BigDecimal freightAmount,
        BigDecimal totalAmount
) {
}
