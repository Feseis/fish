package me.feseis.fish.logistics.controller;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.ai.AiOrderChatService;
import me.feseis.fish.logistics.vo.ai.AiOrderChatReqVO;
import me.feseis.fish.logistics.vo.ai.AiOrderChatRespVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 智能下单接口。需要登录，由 AuthInterceptor 注入账号；不做服务端会话。
 */
@RestController
@RequestMapping("/logistics/ai")
@RequiredArgsConstructor
public class AiOrderController {

    private final AiOrderChatService aiOrderChatService;

    @PostMapping("/orders/chat")
    public AiOrderChatRespVO chat(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestBody AiOrderChatReqVO req) {
        return aiOrderChatService.chat(accountId, req);
    }
}
