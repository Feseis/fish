package me.feseis.fish.logistics.vo.ai;

import java.math.BigDecimal;

/**
 * 下单草稿。随每轮对话由客户端携带，服务端只当作输入，全部重新校验。
 */
public record AiOrderDraftVO(
        AiAddressDraftVO sender,
        AiAddressDraftVO receiver,
        String itemName,
        Integer categoryId,
        String categoryName,
        BigDecimal weightKg,
        String remark
) {
}
