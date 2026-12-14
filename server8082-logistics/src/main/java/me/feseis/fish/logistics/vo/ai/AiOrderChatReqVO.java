package me.feseis.fish.logistics.vo.ai;

import java.util.List;

/**
 * 智能下单对话入参。无服务端会话：最近消息与当前草稿每轮随请求携带。
 */
public record AiOrderChatReqVO(
        List<AiChatMessageVO> messages,
        AiOrderDraftVO draft,
        AiSelectionVO selection
) {
}
