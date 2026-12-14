package me.feseis.fish.logistics.vo.ai;

/**
 * 一轮对话消息。role 只允许 user / assistant，由服务端校验。
 */
public record AiChatMessageVO(String role, String content) {
}
