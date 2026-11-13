package me.feseis.fish.payment.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.service.PaymentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 支付单过期关闭。只做状态收口，不调渠道；
 * 关闭后迟到的支付由 PaymentPaidService 记为「关闭后迟到支付」。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentExpireJob {

    private final PaymentService paymentService;

    @Scheduled(
            fixedDelayString = "${payment.schedule.expire-delay-ms:60000}",
            initialDelayString = "${payment.schedule.initial-delay-ms:30000}")
    public void closeExpired() {
        int affected = paymentService.closeExpired();
        if (affected > 0) {
            log.info("支付单过期关闭 affected={}", affected);
        }
    }
}
