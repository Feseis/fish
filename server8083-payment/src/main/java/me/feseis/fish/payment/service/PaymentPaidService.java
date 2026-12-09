package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.exp.BizException;
import me.feseis.fish.payment.exp.ErrorCode;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.RefundMapper;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import me.feseis.fish.payment.mapper.model.RefundRow;
import me.feseis.fish.payment.support.PaymentNoGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 渠道支付成功入账。sync 与异步通知共用，三种结果：正常入账、重复通知幂等、关闭后迟到支付。
 * 关闭后迟到支付与重复支付都会落待退款单并告警，避免渠道已收款而本地不记账。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentPaidService {

    private static final int CHANNEL_ALIPAY = 2;
    private static final int STATUS_PAID = 2;
    private static final int STATUS_CLOSED = 4;

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_PAYMENT_SUCCESS = 3;

    private static final int REFUND_PENDING = 1;
    private static final int REFUND_SOURCE_EXCEPTION = 2;
    private static final int REFUND_SOURCE_MANUAL = 3;

    private static final String TEMPLATE_ALERT = "ALERT_NOTICE";

    private final PaymentMapper paymentMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final RefundMapper refundMapper;
    private final PaymentNoGenerator paymentNoGenerator;
    private final PaymentSmsClient smsClient;

    @Value("${payment.alert.phone:}")
    private String alertPhone;

    @Transactional
    public void applyPaid(String paymentId, String tradeNo, LocalDateTime paidAt) {
        if (tradeNo == null || tradeNo.isBlank()) {
            throw BizException.of(ErrorCode.CHANNEL_ERROR, "渠道交易号为空");
        }

        Optional<PaymentRow> sameTrade = paymentMapper.findByChannelTradeNo(CHANNEL_ALIPAY, tradeNo);
        if (sameTrade.isPresent()) {
            return;
        }

        PaymentRow current = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));

        boolean duplicate = paymentMapper.findActiveByBiz(current.getBizType(), current.getBizId()).stream()
                .anyMatch(item -> Integer.valueOf(STATUS_PAID).equals(item.getStatus())
                        && item.getPaidBizKey() != null
                        && !item.getPaymentId().equals(paymentId));

        int updated;
        try {
            updated = duplicate
                    ? paymentMapper.markDuplicateChannelPaid(paymentId, tradeNo, paidAt)
                    : paymentMapper.applyPaid(paymentId, tradeNo, paidAt);
        } catch (DuplicateKeyException e) {
            // 并发回调撞 uk_paid_biz：该业务已有成功单或本渠道流水已入账，按重复支付收口，不抛出。
            if (paymentMapper.findByChannelTradeNo(CHANNEL_ALIPAY, tradeNo).isPresent()) {
                return;
            }
            duplicate = true;
            updated = paymentMapper.markDuplicateChannelPaid(paymentId, tradeNo, paidAt);
        }

        if (updated == 1) {
            if (duplicate) {
                createPendingRefund(current, REFUND_SOURCE_MANUAL, "重复支付退款");
                alertAfterCommit("重复支付待退款", current, tradeNo);
                return;
            }
            paymentMapper.findById(paymentId).ifPresent(paid ->
                    outboxMapper.insert(eventId(EVENT_PAYMENT_SUCCESS, paid.getBizType(), paid.getBizId(), paymentId),
                            TARGET_LOGISTICS, EVENT_PAYMENT_SUCCESS,
                            paid.getBizType(), paid.getBizId(), paymentId, null));
            paySuccessAfterCommit(current);
            return;
        }

        PaymentRow latest = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (Integer.valueOf(STATUS_PAID).equals(latest.getStatus())) {
            return;
        }
        if (Integer.valueOf(STATUS_CLOSED).equals(latest.getStatus())) {
            paymentMapper.markLatePaid(paymentId, tradeNo, paidAt);
            createPendingRefund(latest, REFUND_SOURCE_EXCEPTION, "关闭后迟到支付退款");
            alertAfterCommit("关闭后迟到支付待退款", latest, tradeNo);
            return;
        }
        throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID);
    }

    /** 重复支付：复用待退款单 + 资金告警，供模拟渠道与渠道回调统一收口。 */
    public void markDuplicateForRefund(PaymentRow payment, String tradeNo) {
        createPendingRefund(payment, REFUND_SOURCE_MANUAL, "重复支付退款");
        alertAfterCommit("重复支付待退款", payment, tradeNo);
    }

    /** 渠道已收款但本单不应占用业务成功位：同一事务落待退款单，按 uk_payment 幂等。 */
    public void createPendingRefund(PaymentRow payment, int refundSource, String reason) {
        if (refundMapper.findByPaymentId(payment.getPaymentId()).isPresent()) {
            return;
        }
        RefundRow refund = new RefundRow();
        refund.setRefundId(UUID.randomUUID().toString());
        refund.setRefundNo(paymentNoGenerator.nextRefundNo());
        refund.setPaymentId(payment.getPaymentId());
        refund.setAmount(payment.getAmount());
        refund.setRefundSource(refundSource);
        refund.setReason(reason);
        refund.setStatus(REFUND_PENDING);
        try {
            refundMapper.insert(refund);
        } catch (DuplicateKeyException e) {
            log.info("退款单已存在，跳过 paymentId={}", payment.getPaymentId());
        }
    }

    /**
     * 事务提交后再发资金告警：回滚不发、提交必发；无事务时直接发送。
     * 短信失败只记录，不影响入账与退款。
     */
    private void alertAfterCommit(String scene, PaymentRow payment, String tradeNo) {
        afterCommit(() -> {
            try {
                alert(scene, payment, tradeNo);
            } catch (RuntimeException e) {
                log.warn("资金告警发送异常 scene={} paymentId={}: {}",
                        scene, payment.getPaymentId(), e.getMessage());
            }
        });
    }

    /** 入账成功通知付款人：仅在成功且非重复支付时调用，事务提交后发送。 */
    private void paySuccessAfterCommit(PaymentRow payment) {
        afterCommit(() -> {
            try {
                boolean sent = smsClient.sendPaySuccess(payment.getPayerPhone(), payment.getAmount(),
                        payment.getPaymentNo(), payment.getPaymentId());
                if (!sent) {
                    log.warn("支付成功通知未送达 paymentId={}", payment.getPaymentId());
                }
            } catch (RuntimeException e) {
                log.warn("支付成功通知发送异常 paymentId={}: {}",
                        payment.getPaymentId(), e.getMessage());
            }
        });
    }

    /** 模拟支付等在事务提交后需要补发支付成功通知的入口。 */
    public void notifyPaySuccess(String paymentId) {
        PaymentRow payment = paymentMapper.findById(paymentId).orElse(null);
        if (payment == null) {
            return;
        }
        paySuccessAfterCommit(payment);
    }

    /** 有事务时注册提交回调，无事务时立即执行。 */
    private void afterCommit(Runnable send) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            send.run();
                        }
                    });
        } else {
            send.run();
        }
    }

    /** 资金异常告警走 sms ALERT_NOTICE，发送失败只记录，不影响入账与退款。 */
    private void alert(String scene, PaymentRow payment, String tradeNo) {
        String text = scene + " paymentNo=" + payment.getPaymentNo()
                + " tradeNo=" + tradeNo + " amount=" + payment.getAmount();
        boolean sent = smsClient.send(alertPhone, TEMPLATE_ALERT, List.of(text),
                "payment:" + payment.getPaymentId());
        if (!sent) {
            log.warn("资金告警未送达 scene={} paymentId={}", scene, payment.getPaymentId());
        }
    }

    private static String eventId(int eventType, int bizType, String bizId, String relatedId) {
        return eventType + ":" + bizType + ":" + bizId + ":" + relatedId;
    }
}
