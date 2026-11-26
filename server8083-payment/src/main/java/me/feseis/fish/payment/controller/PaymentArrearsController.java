package me.feseis.fish.payment.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.PaymentService;
import me.feseis.fish.payment.vo.PaymentRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 退回运费欠费：查询与结清。内部接口，不鉴权，仅限局域网演示。
 */
@RestController
@RequestMapping("/payment/arrears")
@RequiredArgsConstructor
public class PaymentArrearsController {

    private final PaymentService paymentService;

    @GetMapping
    public List<PaymentRespVO> list(@RequestParam String phone) {
        return paymentService.arrears(phone);
    }

    @PostMapping("/{paymentId}/settle")
    public PaymentRespVO settle(@PathVariable String paymentId) {
        return paymentService.settleArrears(paymentId);
    }
}
