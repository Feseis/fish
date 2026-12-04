package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.LogisticsClient;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.model.PaymentOutboxRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * payment_outbox 投递器。按租约逐行认领事件，HTTP 投递不占用数据库事务或命名锁。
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
    private static final long LEASE_SECONDS = 300;

    private final PaymentOutboxMapper outboxMapper;
    private final LogisticsClient logisticsClient;
    private final PaymentSmsClient smsClient;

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
        String leaseOwner = UUID.randomUUID().toString();
        int claimed = ignoreBackoff
                ? outboxMapper.claimPending(TARGET_LOGISTICS, leaseOwner, (int) LEASE_SECONDS, limit)
                : outboxMapper.claimDue(TARGET_LOGISTICS, leaseOwner, (int) LEASE_SECONDS, limit);
        if (claimed == 0) {
            return;
        }
        for (PaymentOutboxRow row : outboxMapper.findClaimed(leaseOwner)) {
            this.dispatchOne(row, leaseOwner);
        }
    }

    private void dispatchOne(PaymentOutboxRow row, String leaseOwner) {
        try {
            this.handle(row);
            if (outboxMapper.markDelivered(row.getPaymentOutboxId(), leaseOwner) != 1) {
                log.warn("支付事件租约已失效，投递结果未回写 eventId={}", row.getPaymentOutboxId());
            }
        } catch (RuntimeException e) {
            String error = truncate(e.getMessage() == null
                    ? e.getClass().getSimpleName() : e.getMessage());
            log.warn("支付事件投递失败 eventId={} waybillId={}: {}",
                    row.getPaymentOutboxId(), row.getBizId(), error);
            int retryCount = row.getRetryCount() == null ? 1 : row.getRetryCount() + 1;
            if (retryCount >= MAX_RETRY) {
                if (outboxMapper.markAbandoned(row.getPaymentOutboxId(), leaseOwner, error) == 1) {
                    log.error("支付事件已放弃，需人工重投 eventId={} eventType={} bizId={}",
                            row.getPaymentOutboxId(), row.getEventType(), row.getBizId());
                    notifyAlert(row, error);
                } else {
                    log.warn("支付事件租约已失效，放弃结果未回写 eventId={}", row.getPaymentOutboxId());
                }
            } else if (outboxMapper.markRetry(row.getPaymentOutboxId(), leaseOwner, retryCount,
                    LocalDateTime.now().plusMinutes(retryCount), error) != 1) {
                log.warn("支付事件租约已失效，重试结果未回写 eventId={}", row.getPaymentOutboxId());
            }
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
                logisticsClient.markWaybillPaid(requireBizId(row));
            }
            case EVENT_REFUND_DONE -> {
                if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
                    log.info("退款完成事件无需回写运单 bizType={} bizId={}",
                            row.getBizType(), row.getBizId());
                    return;
                }
                logisticsClient.markRefundDone(requireBizId(row));
            }
            case EVENT_COLLECT_TIMEOUT -> {
                if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
                    log.info("到付超时事件无需报备运单 bizType={} bizId={}",
                            row.getBizType(), row.getBizId());
                    return;
                }
                logisticsClient.notifyCollectTimeout(requireBizId(row));
            }
            case EVENT_PAYMENT_TIMEOUT -> {
                if (!Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())) {
                    log.info("支付超时事件无需收口运单 bizType={} bizId={}",
                            row.getBizType(), row.getBizId());
                    return;
                }
                logisticsClient.notifyPaymentTimeout(requireBizId(row));
            }
            default -> throw new IllegalStateException("未实现的支付事件：" + eventType);
        }
    }

    private static String requireBizId(PaymentOutboxRow row) {
        if (row.getBizId() == null || row.getBizId().isBlank()) {
            throw new IllegalStateException("事件缺少 bizId eventId=" + row.getPaymentOutboxId());
        }
        return row.getBizId();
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
