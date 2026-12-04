package me.feseis.fish.logistics.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.mapper.EventOutboxMapper;
import me.feseis.fish.logistics.mapper.model.EventOutboxRow;
import me.feseis.fish.logistics.vo.outbox.OutboxDispatchRespVO;
import org.springframework.stereotype.Service;

/**
 * 跨库事件投递。当前只处理 event_type=3 业务终止 → payment。
 * 手动 dispatch 立即补投；定时任务按 next_retry_at 投递。
 * 多实例靠 event_outbox 的数据库租约认领，HTTP 调用不在任何锁内。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxDispatchService {

    private static final int TARGET_PAYMENT = 3;
    private static final int EVENT_TYPE_BIZ_TERMINATED = 3;
    private static final int MAX_RETRY = 3;
    private static final int STATUS_DELIVERED = 2;
    private static final int STATUS_RETRY = 3;
    private static final int STATUS_ABANDONED = 4;
    /** 单次投递租约时长；需覆盖一批事件的 HTTP 最坏耗时。 */
    private static final Duration LEASE_TTL = Duration.ofMinutes(5);

    private final EventOutboxMapper eventOutboxMapper;
    private final PaymentClient paymentClient;

    public OutboxDispatchRespVO dispatch(int limit) {
        return dispatch(limit, true);
    }

    /** 定时投递：只处理已到 next_retry_at 的事件。 */
    public OutboxDispatchRespVO dispatchDue(int limit) {
        return dispatch(limit, false);
    }

    /** 死信重投：已放弃事件放回待投递；事件不存在或不是死信状态时返回 false。 */
    public boolean retryAbandoned(Long eventOutboxId) {
        int affected = eventOutboxMapper.resetAbandoned(eventOutboxId);
        if (affected == 0) {
            log.warn("死信重投未生效 eventOutboxId={}", eventOutboxId);
            return false;
        }
        log.info("死信已重置为待投递 eventOutboxId={}", eventOutboxId);
        return true;
    }

    private OutboxDispatchRespVO dispatch(int limit, boolean ignoreBackoff) {
        LocalDateTime now = LocalDateTime.now();
        List<EventOutboxRow> candidates = ignoreBackoff
                ? eventOutboxMapper.findPending(TARGET_PAYMENT, now, limit)
                : eventOutboxMapper.findDue(TARGET_PAYMENT, now, limit);

        String leaseOwner = UUID.randomUUID().toString();
        for (EventOutboxRow candidate : candidates) {
            eventOutboxMapper.claimLease(candidate.getEventOutboxId(), leaseOwner,
                    now.plus(LEASE_TTL), now);
        }
        List<EventOutboxRow> claimed = candidates.isEmpty()
                ? List.of()
                : eventOutboxMapper.findLeased(leaseOwner);

        int delivered = 0;
        int retried = 0;
        int abandoned = 0;
        List<OutboxDispatchRespVO.Item> details = new ArrayList<>();

        for (EventOutboxRow row : claimed) {
            Long eventOutboxId = row.getEventOutboxId();
            try {
                handle(row);
                if (eventOutboxMapper.markDelivered(eventOutboxId, leaseOwner) == 1) {
                    delivered++;
                    details.add(new OutboxDispatchRespVO.Item(eventOutboxId, STATUS_DELIVERED, null));
                } else {
                    log.warn("事件标记已投递未生效，状态可能已被其他实例变更 eventOutboxId={}", eventOutboxId);
                }
            } catch (RuntimeException e) {
                String error = truncate(e.getMessage());
                log.warn("事件投递失败 eventOutboxId={} waybillId={}: {}",
                        eventOutboxId, row.getWaybillId(), error);
                int expectedRetryCount = row.getRetryCount() == null ? 0 : row.getRetryCount();
                int retryCount = expectedRetryCount + 1;
                if (retryCount >= MAX_RETRY) {
                    if (eventOutboxMapper.markAbandoned(eventOutboxId, error, leaseOwner) == 1) {
                        abandoned++;
                        details.add(new OutboxDispatchRespVO.Item(
                                eventOutboxId, STATUS_ABANDONED, error));
                    } else {
                        log.warn("事件标记已放弃未生效 eventOutboxId={}", eventOutboxId);
                    }
                } else if (eventOutboxMapper.markRetry(eventOutboxId, expectedRetryCount, retryCount,
                        LocalDateTime.now().plusMinutes(retryCount), error, leaseOwner) == 1) {
                    retried++;
                    details.add(new OutboxDispatchRespVO.Item(eventOutboxId, STATUS_RETRY, error));
                } else {
                    log.warn("事件标记待重试未生效，重试次数已被其他实例推进 eventOutboxId={}", eventOutboxId);
                }
            } finally {
                eventOutboxMapper.releaseLease(eventOutboxId, leaseOwner);
            }
        }

        return new OutboxDispatchRespVO(candidates.size(), delivered, retried, abandoned, details);
    }

    private void handle(EventOutboxRow row) {
        if (!Integer.valueOf(EVENT_TYPE_BIZ_TERMINATED).equals(row.getEventType())) {
            throw new IllegalStateException("未实现的事件类型：" + row.getEventType());
        }
        paymentClient.notifyBizTerminated(row.getWaybillId(), row.getBizType(), row.getBizId(),
                row.getEventOutboxId());
    }

    private static String truncate(String message) {
        if (message == null || message.isBlank()) {
            return "未知错误";
        }
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
