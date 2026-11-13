package me.feseis.fish.payment.job;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.PaymentOutboxDispatchService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** payment_outbox 定时投递：只处理已到 next_retry_at 的事件。 */
@Component
@RequiredArgsConstructor
public class PaymentOutboxJob {

    private static final int BATCH_SIZE = 50;

    private final PaymentOutboxDispatchService dispatchService;

    @Scheduled(
            fixedDelayString = "${payment.schedule.outbox-delay-ms:60000}",
            initialDelayString = "${payment.schedule.initial-delay-ms:30000}")
    public void dispatchDue() {
        dispatchService.dispatchDue(BATCH_SIZE);
    }
}
