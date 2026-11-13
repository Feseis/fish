package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.LogisticsClient;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.model.PaymentOutboxRow;
import org.springframework.stereotype.Service;

/**
 * payment_outbox 投递器。当前只处理 event_type=3 支付成功 → logistics 回写 pay_status。
 * 手动 dispatch 立即补投；定时任务按 next_retry_at 投递。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOutboxDispatchService {

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_PAYMENT_SUCCESS = 3;
    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int MAX_RETRY = 3;

    private final PaymentOutboxMapper outboxMapper;
    private final LogisticsClient logisticsClient;
    private final ReentrantLock lock = new ReentrantLock();

    /** 手动/同步投递：忽略 next_retry_at，立即补投，失败只记录不抛出。 */
    public void dispatch(int limit) {
        dispatch(limit, true);
    }

    /** 定时投递：只处理已到 next_retry_at 的事件。 */
    public void dispatchDue(int limit) {
        dispatch(limit, false);
    }

    private void dispatch(int limit, boolean ignoreBackoff) {
        if (!lock.tryLock()) {
            log.info("支付事件投递正在执行，本次跳过");
            return;
        }
        try {
            List<PaymentOutboxRow> pending = ignoreBackoff
                    ? outboxMapper.findPending(TARGET_LOGISTICS, limit)
                    : outboxMapper.findDue(TARGET_LOGISTICS, LocalDateTime.now(), limit);
            for (PaymentOutboxRow row : pending) {
                try {
                    this.handle(row);
                    outboxMapper.markDelivered(row.getPaymentOutboxId());
                } catch (RuntimeException e) {
                    String error = truncate(e.getMessage() == null
                            ? e.getClass().getSimpleName() : e.getMessage());
                    log.warn("支付事件投递失败 eventId={} waybillId={}: {}",
                            row.getPaymentOutboxId(), row.getBizId(), error);
                    int retryCount = row.getRetryCount() == null ? 1 : row.getRetryCount() + 1;
                    if (retryCount >= MAX_RETRY) {
                        outboxMapper.markAbandoned(row.getPaymentOutboxId(), error);
                    } else {
                        outboxMapper.markRetry(row.getPaymentOutboxId(), retryCount,
                                LocalDateTime.now().plusMinutes(retryCount), error);
                    }
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private void handle(PaymentOutboxRow row) {
        if (!Integer.valueOf(EVENT_PAYMENT_SUCCESS).equals(row.getEventType())) {
            throw new IllegalStateException("未实现的支付事件：" + row.getEventType());
        }
        if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
            throw new IllegalStateException("暂不支持的支付业务类型：" + row.getBizType());
        }
        logisticsClient.markWaybillPaid(row.getBizId());
    }

    private static String truncate(String message) {
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
