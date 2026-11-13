package me.feseis.fish.auth.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.auth.service.SessionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 会话过期落状态。只做状态收口，不吊销 Redis access；
 * access 到期后由 TokenService 自行失效。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionExpireJob {

    private final SessionService sessionService;

    @Scheduled(
            fixedDelayString = "${auth.schedule.session-expire-delay-ms:60000}",
            initialDelayString = "${auth.schedule.initial-delay-ms:30000}")
    public void closeExpired() {
        int affected = sessionService.closeExpiredSessions();
        if (affected > 0) {
            log.info("会话过期落状态 affected={}", affected);
        }
    }
}
