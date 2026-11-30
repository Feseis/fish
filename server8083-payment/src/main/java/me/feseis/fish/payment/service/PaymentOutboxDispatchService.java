package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.LogisticsClient;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.model.PaymentOutboxRow;
import org.springframework.beans.factory.annotation.Value;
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
    private static final int EVENT_REFUND_DONE = 2;
    private static final int EVENT_COLLECT_TIMEOUT = 1;
    private static final int EVENT_PAYMENT_TIMEOUT = 4;
    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int MAX_RETRY = 3;

    private final PaymentOutboxMapper outboxMapper;
    private final LogisticsClient logisticsClient;
    private final PaymentSmsClient smsClient;
    private final ReentrantLock lock = new ReentrantLock();

    @Value("${payment.alert.phone:}")
    private String alertPhone;

    /** 手动/同步投递：忽略 next_retry_at，立即补投，失败只记录不抛出。 */
    public void dispatch(int limit) {
        dispatch(limit, true);
    }

    /** 定时投递：只处理已到 next_retry_at 的事件。 */
    public void dispatchDue(int limit) {
        dispatch(limit, false);
    }

    /** 已放弃事件人工重投：重置状态后立即补投。 */
    public void retryAbandoned(Long paymentOutboxId) {
        if (outboxMapper.resetAbandoned(paymentOutboxId) != 1) {
            throw new IllegalStateException("事件不是已放弃状态：" + paymentOutboxId);
        }
        dispatch(10);
    }

    private void dispatch(int limit, boolean ignoreBackoff) {
        if (!lock.tryLock()) {
            log.info("支付事件投递正在执行，本次跳过");
            return;
        }
        Integer acquired = null;
        try {
            acquired = outboxMapper.acquireDispatchLock();
            if (acquired == null || acquired != 1) {
                log.info("其他实例正在投递支付事件，本次跳过");
                return;
            }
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
                        log.error("支付事件已放弃，需人工重投 eventId={} eventType={} bizId={}",
                                row.getPaymentOutboxId(), row.getEventType(), row.getBizId());
                        notifyAlert(row, error);
                    } else {
                        outboxMapper.markRetry(row.getPaymentOutboxId(), retryCount,
                                LocalDateTime.now().plusMinutes(retryCount), error);
                    }
                }
            }
        } finally {
            if (acquired != null && acquired == 1) {
                outboxMapper.releaseDispatchLock();
            }
            lock.unlock();
        }
    }

    private void handle(PaymentOutboxRow row) {
        int eventType = row.getEventType() == null ? 0 : row.getEventType();
        switch (eventType) {
            case EVENT_PAYMENT_SUCCESS -> {
                if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
                    log.info("支付成功事件无需回写物流 bizType={} bizId={}",
                            row.getBizType(), row.getBizId());
                    return;
                }
                logisticsClient.markWaybillPaid(row.getBizId());
            }
            case EVENT_REFUND_DONE ->
                    log.info("退款完成事件已送达 logistics paymentId={} refundId={}",
                            row.getPaymentId(), row.getRefundId());
            case EVENT_COLLECT_TIMEOUT ->
                    log.info("到付超时报备已送达 logistics paymentId={} bizId={}",
                            row.getPaymentId(), row.getBizId());
            case EVENT_PAYMENT_TIMEOUT -> {
                if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
                    log.info("支付超时事件无需收口运单 bizType={} bizId={}",
                            row.getBizType(), row.getBizId());
                    return;
                }
                logisticsClient.notifyPaymentTimeout(row.getBizId());
            }
            default -> throw new IllegalStateException("未实现的支付事件：" + eventType);
        }
    }

    private void notifyAlert(PaymentOutboxRow row, String error) {
        if (alertPhone == null || alertPhone.isBlank()) {
            return;
        }
        String text = "事件已放弃 eventId=" + row.getPaymentOutboxId()
                + " type=" + row.getEventType() + " bizId=" + row.getBizId()
                + " err=" + error;
        if (text.length() > 200) {
            text = text.substring(0, 200);
        }
        smsClient.send(alertPhone, "ALERT_NOTICE", List.of(text),
                "outbox:" + row.getPaymentOutboxId());
    }

    private static String truncate(String message) {
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
