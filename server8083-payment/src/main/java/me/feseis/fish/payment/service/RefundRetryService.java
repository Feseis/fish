package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.exp.BizException;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.RefundMapper;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import me.feseis.fish.payment.mapper.model.RefundRow;
import me.feseis.fish.payment.mapper.model.RefundTaskRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 支付宝退款回查：扫描待退款单，逐条短事务处理，渠道调用在事务外。
 * 重试复用已落库的 refundNo 作为 out_request_no（渠道按该字段幂等）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundRetryService {

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_REFUND_DONE = 2;
    private static final int MAX_RETRY = 3;
    private static final int STATUS_FAILED = 3;
    private static final long LEASE_SECONDS = 300;
    private static final String TEMPLATE_ALERT = "ALERT_NOTICE";

    private final RefundMapper refundMapper;
    private final PaymentMapper paymentMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final AlipayPaymentService alipayPaymentService;
    private final PaymentSmsClient smsClient;
    private final TransactionTemplate transactionTemplate;

    @Value("${payment.alert.phone:}")
    private String alertPhone;

    public int retryPending(int limit) {
        String leaseOwner = UUID.randomUUID().toString();
        int done = 0;
        for (RefundTaskRow row : refundMapper.listPendingAlipay(limit)) {
            if (refundMapper.claim(row.getRefundId(), leaseOwner, (int) LEASE_SECONDS) != 1) {
                // 其他实例已认领或状态已变化
                continue;
            }
            try {
                if (process(row, leaseOwner)) {
                    done++;
                }
            } catch (RuntimeException e) {
                // 本地异常不吞：先释放租约再上抛，避免行被占满一个租约周期
                refundMapper.release(row.getRefundId(), leaseOwner);
                throw e;
            }
        }
        return done;
    }

    private boolean process(RefundTaskRow row, String leaseOwner) {
        try {
            alipayPaymentService.refund(row.getPaymentNo(), row.getRefundNo(), row.getAmount());
        } catch (BizException e) {
            // 只对渠道明确失败计数；本地异常不吞，由调用方释放租约后上抛
            handleChannelFailure(row, leaseOwner, e);
            return false;
        }
        Integer updated = transactionTemplate.execute(tx -> {
            int changed = refundMapper.markRefundedByLease(row.getRefundId(), leaseOwner,
                    "ALIPAY-R-" + row.getRefundNo(), LocalDateTime.now());
            if (changed != 1) {
                return 0;
            }
            paymentMapper.markRefunded(row.getPaymentId());
            outboxMapper.insert(EVENT_REFUND_DONE + ":" + row.getPaymentId() + ":" + row.getRefundId(),
                    TARGET_LOGISTICS, EVENT_REFUND_DONE,
                    row.getBizType(), row.getBizId(), row.getPaymentId(), row.getRefundId());
            return 1;
        });
        if (updated == null || updated != 1) {
            log.warn("退款租约已失效，成功结果未回写 refundNo={}", row.getRefundNo());
            return false;
        }
        sendRefundDoneNotice(row);
        return true;
    }

    /** 退款成功回写后通知付款人：取支付单手机号，发送失败只记录，不影响回查。 */
    private void sendRefundDoneNotice(RefundTaskRow row) {
        PaymentRow payment = paymentMapper.findById(row.getPaymentId()).orElse(null);
        if (payment == null) {
            log.warn("退款完成通知跳过：支付单不存在 paymentId={}", row.getPaymentId());
            return;
        }
        try {
            boolean sent = smsClient.sendRefundDone(payment.getPayerPhone(), row.getAmount(),
                    row.getRefundNo(), row.getRefundId());
            if (!sent) {
                log.warn("退款完成通知未送达 refundNo={}", row.getRefundNo());
            }
        } catch (RuntimeException e) {
            log.warn("退款完成通知发送异常 refundNo={}: {}", row.getRefundNo(), e.getMessage());
        }
    }

    private void handleChannelFailure(RefundTaskRow row, String leaseOwner, RuntimeException e) {
        int retryCount = (row.getRetryCount() == null ? 0 : row.getRetryCount()) + 1;
        String reason = truncate("退款重试失败(" + retryCount + "/" + MAX_RETRY + ")：" + e.getMessage());
        int updated = refundMapper.markRetryFailed(row.getRefundId(), leaseOwner, MAX_RETRY, reason);
        if (updated != 1) {
            log.warn("退款租约已失效，失败结果未回写 refundNo={}", row.getRefundNo());
            return;
        }
        RefundRow latest = refundMapper.findById(row.getRefundId()).orElse(null);
        boolean terminal = latest != null && Integer.valueOf(STATUS_FAILED).equals(latest.getStatus());
        log.warn("退款回查未成功 refundNo={} retry={} terminal={}: {}",
                row.getRefundNo(), retryCount, terminal, e.getMessage());
        if (terminal) {
            alert(row, reason);
        }
    }

    /** 退款重试达上限：先落 ERROR 日志，再按配置的告警手机号尝试短信，不依赖手机号是否存在。 */
    private void alert(RefundTaskRow row, String reason) {
        String text = truncate("退款重试失败 refundNo=" + row.getRefundNo()
                + " paymentNo=" + row.getPaymentNo() + " amount=" + row.getAmount()
                + " remark=" + reason);
        log.error("退款重试失败终态 refundNo={} reason={}", row.getRefundNo(), reason);
        if (alertPhone == null || alertPhone.isBlank()) {
            log.warn("未配置告警手机号，退款终态仅记录日志 refundNo={}", row.getRefundNo());
            return;
        }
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
