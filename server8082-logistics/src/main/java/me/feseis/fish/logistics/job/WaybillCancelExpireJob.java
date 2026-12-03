package me.feseis.fish.logistics.job;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.WaybillCancelExpireService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 待生效取消超时收敛：每小时扫描一次，超过 24 小时未生效的取消置为已失效。 */
@Component
@RequiredArgsConstructor
public class WaybillCancelExpireJob {

    private static final int BATCH_SIZE = 50;

    private final WaybillCancelExpireService expireService;

    @Scheduled(
            fixedDelayString = "${logistics.schedule.cancel-expire-delay-ms:3600000}",
            initialDelayString = "${logistics.schedule.initial-delay-ms:30000}")
    public void expirePending() {
        expireService.expire(BATCH_SIZE);
    }
}
