package me.feseis.fish.auth.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.auth.service.AuthOutboxDispatchService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 认证事件定时投递：姓名变更同步到物流员工与培训记录。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthOutboxJob {

    private final AuthOutboxDispatchService dispatchService;

    @Scheduled(
            fixedDelayString = "${auth.schedule.outbox-delay-ms:60000}",
            initialDelayString = "${auth.schedule.initial-delay-ms:30000}")
    public void dispatch() {
        int delivered = this.dispatchService.dispatchDue(50);
        if (delivered > 0) {
            log.info("认证事件投递完成 delivered={}", delivered);
        }
    }
}
