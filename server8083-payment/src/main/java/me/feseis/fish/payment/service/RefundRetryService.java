package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.RefundMapper;
import me.feseis.fish.payment.mapper.model.RefundTaskRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 支付宝退款回查：扫描待退款单，重复调用渠道退款接口（渠道按 out_request_no 幂等）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundRetryService {

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_REFUND_DONE = 2;
    private static final int MAX_RETRY = 3;
    private static final String TEMPLATE_ALERT = "ALERT_NOTICE";

    private final RefundMapper refundMapper;
    private final PaymentMapper paymentMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final AlipayPaymentService alipayPaymentService;
    private final PaymentSmsClient smsClient;

    @Value("${payment.alert.phone:}")
    private String alertPhone;

    @Transactional
    public int retryPending(int limit) {
        int done = 0;
        for (RefundTaskRow row : refundMapper.listPendingAlipay(limit)) {
            try {
                alipayPaymentService.refund(row.getPaymentNo(), row.getRefundNo(), row.getAmount());
                refundMapper.markRefunded(row.getRefundId(),
                        "ALIPAY-R-" + row.getRefundNo(), LocalDateTime.now());
                paymentMapper.markRefunded(row.getPaymentId());
                outboxMapper.insert(EVENT_REFUND_DONE + ":" + row.getPaymentId() + ":" + row.getRefundId(),
                        TARGET_LOGISTICS, EVENT_REFUND_DONE,
                        row.getBizType(), row.getBizId(), row.getPaymentId(), row.getRefundId());
                done++;
            } catch (RuntimeException e) {
                int retryCount = (row.getRetryCount() == null ? 0 : row.getRetryCount()) + 1;
                boolean terminal = retryCount >= MAX_RETRY;
                String reason = truncate("退款重试失败(" + retryCount + "/" + MAX_RETRY + ")：" + e.getMessage());
                int updated = refundMapper.markRetryFailed(row.getRefundId(), MAX_RETRY, reason);
                log.warn("退款回查未成功 refundNo={} retry={} terminal={}: {}",
                        row.getRefundNo(), retryCount, terminal, e.getMessage());
                if (updated > 0 && terminal) {
                    alert(row, reason);
                }
            }
        }
        return done;
    }

    /** 退款重试达上限告警走 sms ALERT_NOTICE，发送失败只记录。 */
    private void alert(RefundTaskRow row, String reason) {
        if (alertPhone == null || alertPhone.isBlank()) {
            return;
        }
        String text = truncate("退款重试失败 refundNo=" + row.getRefundNo()
                + " paymentNo=" + row.getPaymentNo() + " amount=" + row.getAmount()
                + " remark=" + reason);
        boolean sent = smsClient.send(alertPhone, TEMPLATE_ALERT, List.of(text),
                "refund:" + row.getRefundId());
        if (!sent) {
            log.warn("退款失败告警未送达 refundNo={}", row.getRefundNo());
        }
    }

    private static String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
