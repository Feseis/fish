package me.feseis.fish.auth.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.auth.client.LogisticsClient;
import me.feseis.fish.auth.mapper.AuthOutboxMapper;
import me.feseis.fish.auth.mapper.model.AuthOutboxRow;
import org.springframework.stereotype.Service;

/**
 * 认证服务跨库事件投递。当前只处理 event_type=1 姓名变更 → 物流。
 * 失败按 1/2 分钟退避，3 次后置为已放弃，需人工重提。
 * 处理前先领取租约，HTTP 调用不在进程内锁里执行。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthOutboxDispatchService {

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_NAME_CHANGED = 1;
    private static final int MAX_RETRY = 3;
    private static final Duration LEASE = Duration.ofMinutes(5);

    private final AuthOutboxMapper authOutboxMapper;
    private final LogisticsClient logisticsClient;
    private final String owner = UUID.randomUUID().toString();

    /** 返回本次成功投递条数，供定时任务决定是否打日志。 */
    public int dispatchDue(int limit) {
        LocalDateTime now = LocalDateTime.now();
        List<AuthOutboxRow> pending = authOutboxMapper.findDue(TARGET_LOGISTICS, now, limit);
        int delivered = 0;
        for (AuthOutboxRow row : pending) {
            Long eventId = row.getAuthOutboxId();
            if (authOutboxMapper.claim(eventId, owner, now, now.plus(LEASE)) != 1) {
                continue;
            }
            try {
                this.handle(row);
                if (authOutboxMapper.markDelivered(eventId, owner) == 1) {
                    delivered++;
                } else {
                    log.warn("认证事件投递状态更新失败 eventId={}", eventId);
                }
            } catch (RuntimeException e) {
                String error = truncate(e.getMessage());
                log.warn("认证事件投递失败 eventId={} accountId={}: {}",
                        eventId, row.getAuthAccountId(), error);
                int expectedRetryCount = row.getRetryCount() == null ? 0 : row.getRetryCount();
                int retryCount = expectedRetryCount + 1;
                int updated;
                if (retryCount >= MAX_RETRY) {
                    updated = authOutboxMapper.markAbandoned(eventId, owner, error);
                } else {
                    updated = authOutboxMapper.markRetry(eventId, owner, expectedRetryCount,
                            retryCount, LocalDateTime.now().plusMinutes(retryCount), error);
                }
                if (updated != 1) {
                    log.warn("认证事件投递状态更新失败 eventId={}", eventId);
                }
            }
        }
        return delivered;
    }

    private void handle(AuthOutboxRow row) {
        if (!Integer.valueOf(EVENT_NAME_CHANGED).equals(row.getEventType())) {
            throw new IllegalStateException("未实现的事件类型：" + row.getEventType());
        }
        if (row.getNewValue() == null || row.getNewValue().isBlank()) {
            throw new IllegalStateException("姓名变更事件缺少新值");
        }
        logisticsClient.notifyNameChanged(row.getAuthAccountId(), row.getNewValue());
    }

    private static String truncate(String message) {
        if (message == null || message.isBlank()) {
            return "未知错误";
        }
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
