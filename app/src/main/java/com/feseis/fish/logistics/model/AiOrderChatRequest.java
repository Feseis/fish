package com.feseis.fish.logistics.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 智能下单对话请求。无服务端会话，最近消息与草稿每轮随请求携带。
 */
public final class AiOrderChatRequest {

    private final List<AiChatMessage> messages;
    private final AiOrderDraft draft;
    private final AiSelection selection;

    public AiOrderChatRequest(List<AiChatMessage> messages, AiOrderDraft draft,
                              AiSelection selection) {
        this.messages = messages == null ? new ArrayList<>() : new ArrayList<>(messages);
        this.draft = draft;
        this.selection = selection;
    }

    public List<AiChatMessage> getMessages() {
        return this.messages;
    }

    public AiOrderDraft getDraft() {
        return this.draft;
    }

    public AiSelection getSelection() {
        return this.selection;
    }
}
