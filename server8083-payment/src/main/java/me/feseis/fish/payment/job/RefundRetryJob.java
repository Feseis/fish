package me.feseis.fish.payment.job;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.RefundRetryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 支付宝退款回查定时任务。 */
@Component
@RequiredArgsConstructor
public class RefundRetryJob {

    private static final int BATCH_SIZE = 20;

    private final RefundRetryService refundRetryService;

    @Scheduled(
            fixedDelayString = "${payment.schedule.refund-retry-delay-ms:300000}",
            initialDelayString = "${payment.schedule.initial-delay-ms:30000}")
    public void retry() {
        refundRetryService.retryPending(BATCH_SIZE);
    }
}
