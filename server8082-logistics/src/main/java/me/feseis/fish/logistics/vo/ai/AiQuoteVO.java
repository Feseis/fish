package me.feseis.fish.logistics.vo.ai;

import java.math.BigDecimal;

/**
 * 运费试算结果，金额单位元。
 */
public record AiQuoteVO(BigDecimal freightAmount, BigDecimal totalAmount, Integer relationId) {
}
