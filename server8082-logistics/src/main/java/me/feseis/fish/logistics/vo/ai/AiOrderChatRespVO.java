package me.feseis.fish.logistics.vo.ai;

import java.util.List;

/**
 * 智能下单对话出参。ready=true 表示信息齐全、地址已验证、运费已试算，可进入确认下单。
 */
public record AiOrderChatRespVO(
        String assistantMessage,
        AiOrderDraftVO draft,
        List<String> missing,
        List<AiIssueVO> issues,
        List<AiOptionVO> options,
        AiQuoteVO quote,
        boolean ready
) {
}
