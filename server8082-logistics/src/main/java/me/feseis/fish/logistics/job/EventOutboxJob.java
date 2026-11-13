package me.feseis.fish.logistics.job;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.OutboxDispatchService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** event_outbox 定时投递：只处理已到 next_retry_at 的事件。 */
@Component
@RequiredArgsConstructor
public class EventOutboxJob {

    private static final int BATCH_SIZE = 50;

    private final OutboxDispatchService dispatchService;

    @Scheduled(
            fixedDelayString = "${logistics.schedule.outbox-delay-ms:60000}",
            initialDelayString = "${logistics.schedule.initial-delay-ms:30000}")
    public void dispatchDue() {
        dispatchService.dispatchDue(BATCH_SIZE);
    }
}
