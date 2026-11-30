package me.feseis.fish.payment.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.PaymentOutboxDispatchService;
import me.feseis.fish.payment.service.PaymentService;
import me.feseis.fish.payment.vo.AppPayRespVO;
import me.feseis.fish.payment.vo.PaymentRespVO;
import me.feseis.fish.payment.vo.PaymentSwitchChannelReqVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付对外接口：查询、模拟支付、渠道查单、关闭。建单已移到内部接口。
 */
@RestController
@RequestMapping("/payment/orders")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentOutboxDispatchService outboxDispatchService;

    @GetMapping("/{paymentId}")
    public PaymentRespVO detail(@PathVariable String paymentId) {
        return paymentService.findById(paymentId);
    }

    @GetMapping
    public List<PaymentRespVO> listByBiz(@RequestParam Integer bizType,
                                         @RequestParam String bizId) {
        return paymentService.findByBiz(bizType, bizId);
    }

    @PostMapping("/{paymentId}/mock-pay")
    public PaymentRespVO mockPay(@PathVariable String paymentId) {
        PaymentRespVO result = paymentService.mockPay(paymentId);
        // 支付成功事务已提交，立即尝试把支付状态投递给物流，失败留待手动重投
        outboxDispatchService.dispatch(10);
        return result;
    }

    @PostMapping("/{paymentId}/sync")
    public PaymentRespVO sync(@PathVariable String paymentId) {
        PaymentRespVO result = paymentService.syncFromChannel(paymentId);
        // 支付宝入账后立即回写物流，避免详情页/列表继续显示待支付
        outboxDispatchService.dispatch(10);
        return result;
    }

    @PostMapping("/{paymentId}/app-pay")
    public AppPayRespVO appPay(@PathVariable String paymentId) {
        return new AppPayRespVO(paymentService.appPay(paymentId));
    }

    @PostMapping("/{paymentId}/close")
    public PaymentRespVO close(@PathVariable String paymentId) {
        return paymentService.close(paymentId);
    }

    @PostMapping("/{paymentId}/switch-channel")
    public PaymentRespVO switchChannel(@PathVariable String paymentId,
                                       @Valid @RequestBody PaymentSwitchChannelReqVO req) {
        return paymentService.switchChannel(paymentId, req.payChannel());
    }
}
