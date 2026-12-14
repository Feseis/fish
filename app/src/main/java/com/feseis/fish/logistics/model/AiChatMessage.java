package com.feseis.fish.logistics.model;

/**
 * 智能下单的一轮对话消息。只允许 user / assistant 两种角色。
 */
public final class AiChatMessage {

    public static final String ROLE_USER = "user";
    public static final String ROLE_ASSISTANT = "assistant";

    private final String role;
    private final String content;

    public AiChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public static AiChatMessage user(String content) {
        return new AiChatMessage(ROLE_USER, content);
    }

    public static AiChatMessage assistant(String content) {
        return new AiChatMessage(ROLE_ASSISTANT, content);
    }

    public String getRole() {
        return this.role;
    }

    public String getContent() {
        return this.content;
    }
}
