package me.feseis.fish.payment.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.PaymentNotifyService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付宝异步通知。必须返回纯文本 success，返回 JSON 会被支付宝当成失败并重试 24 小时。
 * 公开接口，安全性完全依赖验签，不要求登录态。
 */
@RestController
@RequiredArgsConstructor
public class AlipayNotifyController {

    private final PaymentNotifyService paymentNotifyService;

    @PostMapping("/payment/alipay/notify")
    String notify(@RequestParam Map<String, String> params) {
        return paymentNotifyService.handleNotify(params);
    }
}
