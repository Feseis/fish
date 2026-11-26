package me.feseis.fish.payment.job;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.service.PaymentRemindService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 到付催付与欠费催收定时任务。 */
@Component
@RequiredArgsConstructor
public class PaymentRemindJob {

    private static final int BATCH_SIZE = 50;

    private final PaymentRemindService remindService;

    @Scheduled(
            fixedDelayString = "${payment.schedule.remind-delay-ms:3600000}",
            initialDelayString = "${payment.schedule.initial-delay-ms:30000}")
    public void remind() {
        remindService.remindDue(BATCH_SIZE);
        remindService.remindArrears(BATCH_SIZE);
    }
}
