package me.feseis.fish.payment.service;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.RefundMapper;
import me.feseis.fish.payment.mapper.model.RefundTaskRow;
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

    private final RefundMapper refundMapper;
    private final PaymentMapper paymentMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final AlipayPaymentService alipayPaymentService;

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
                log.warn("退款回查未成功 refundNo={}: {}", row.getRefundNo(), e.getMessage());
            }
        }
        return done;
    }
}
