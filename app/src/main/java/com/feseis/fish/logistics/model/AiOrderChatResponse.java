package com.feseis.fish.logistics.model;

import java.util.List;

/**
 * 智能下单对话响应。ready=true 表示信息齐全、地址已验证、运费已试算。
 */
public final class AiOrderChatResponse {

    private final String assistantMessage;
    private final AiOrderDraft draft;
    private final List<AiOption> options;
    private final AiQuote quote;
    private final boolean ready;

    public AiOrderChatResponse(String assistantMessage, AiOrderDraft draft,
                               List<AiOption> options, AiQuote quote, boolean ready) {
        this.assistantMessage = assistantMessage;
        this.draft = draft;
        this.options = options;
        this.quote = quote;
        this.ready = ready;
    }

    public String getAssistantMessage() {
        return this.assistantMessage;
    }

    public AiOrderDraft getDraft() {
        return this.draft;
    }

    public List<AiOption> getOptions() {
        return this.options;
    }

    public AiQuote getQuote() {
        return this.quote;
    }

    public boolean isReady() {
        return this.ready;
    }
}
