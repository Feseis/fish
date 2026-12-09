package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.api.dto.BizTerminatedReqDTO;
import me.feseis.fish.payment.api.dto.BizTerminatedRespDTO;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.RefundMapper;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import me.feseis.fish.payment.mapper.model.RefundRow;
import me.feseis.fish.payment.support.PaymentNoGenerator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 业务终止结算：运单取消或退回时，关闭该运单下未支付的支付单，已支付单建全额退款。
 * 退款单先短事务落库提交，渠道退款在事务外调用，成功后再短事务回写，避免长事务包裹 HTTP。
 * 幂等由 refund.uk_payment 兜底，事件重复投递不会产生第二笔退款。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentSettlementService {

    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int BIZ_TYPE_WAYBILL_CANCEL = 2;

    private static final int STATUS_PENDING = 1;
    private static final int STATUS_PAID = 2;
    private static final int STATUS_FAILED = 3;

    private static final int CHANNEL_MOCK = 1;

    private static final int REFUND_PENDING = 1;
    private static final int REFUND_SOURCE_CANCEL = 1;
    private static final int REFUND_SOURCE_MANUAL = 3;
    private static final int REFUND_SOURCE_RETURN = 4;

    private static final int OUTBOX_TARGET_LOGISTICS = 2;
    private static final int OUTBOX_REFUND_DONE = 2;

    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;
    private final PaymentOutboxMapper paymentOutboxMapper;
    private final PaymentNoGenerator paymentNoGenerator;
    private final AlipayPaymentService alipayPaymentService;
    private final PaymentSmsClient smsClient;
    private final TransactionTemplate transactionTemplate;

    public BizTerminatedRespDTO settle(BizTerminatedReqDTO req) {
        List<PaymentRow> rows = paymentMapper.findByBizAll(BIZ_TYPE_WAYBILL, req.waybillId());
        LocalDateTime now = LocalDateTime.now();
        int closed = 0;
        int refunded = 0;
        int skipped = 0;

        for (PaymentRow row : rows) {
            int status = row.getStatus() == null ? 0 : row.getStatus();
            if (status == STATUS_PENDING || status == STATUS_FAILED) {
                Integer affected = transactionTemplate.execute(
                        tx -> paymentMapper.close(row.getPaymentId(), now));
                closed += affected == null ? 0 : affected;
            } else if (status == STATUS_PAID) {
                RefundRow refund = createRefund(row, req);
                if (refund == null) {
                    skipped++;
                    continue;
                }
                if (!Integer.valueOf(CHANNEL_MOCK).equals(row.getPayChannel())) {
                    try {
                        alipayPaymentService.refund(row.getPaymentNo(), refund.getRefundNo(),
                                refund.getAmount());
                    } catch (RuntimeException e) {
                        // 渠道退款失败：退款单停在待退款，由回查任务或人工补偿重试
                        log.warn("渠道退款失败，退款单待处理 paymentId={} refundNo={}: {}",
                                row.getPaymentId(), refund.getRefundNo(), e.getMessage());
                        refunded++;
                        continue;
                    }
                }
                markRefunded(row, refund, now);
                refunded++;
            } else {
                skipped++;
            }
        }
        return new BizTerminatedRespDTO(closed, refunded, skipped);
    }

    /** 退款单短事务落库并提交；已有退款单或并发撞唯一键返回 null。 */
    private RefundRow createRefund(PaymentRow payment, BizTerminatedReqDTO req) {
        if (refundMapper.findByPaymentId(payment.getPaymentId()).isPresent()) {
            return null;
        }

        RefundRow refund = new RefundRow();
        refund.setRefundId(UUID.randomUUID().toString());
        refund.setPaymentId(payment.getPaymentId());
        refund.setAmount(payment.getAmount());
        refund.setRefundSource(refundSourceOf(req.bizType()));
        refund.setReason(refundReasonOf(payment, req.bizType()));
        refund.setStatus(REFUND_PENDING);
        try {
            transactionTemplate.execute(tx -> {
                refund.setRefundNo(paymentNoGenerator.nextRefundNo());
                refundMapper.insert(refund);
                return null;
            });
        } catch (DuplicateKeyException e) {
            return null;
        }
        return refund;
    }

    /** 退款成功回写短事务：退款单、支付单与退款完成事件同事务提交。 */
    private void markRefunded(PaymentRow payment, RefundRow refund, LocalDateTime now) {
        String channelRefundNo = Integer.valueOf(CHANNEL_MOCK).equals(payment.getPayChannel())
                ? "MOCK-R-" + refund.getRefundNo()
                : "ALIPAY-R-" + refund.getRefundNo();
        String refundEventId = OUTBOX_REFUND_DONE + ":" + payment.getBizType() + ":"
                + payment.getBizId() + ":" + refund.getRefundId();
        transactionTemplate.execute(tx -> {
            refundMapper.markRefunded(refund.getRefundId(), channelRefundNo, now);
            paymentMapper.markRefunded(payment.getPaymentId());
            paymentOutboxMapper.insert(refundEventId, OUTBOX_TARGET_LOGISTICS, OUTBOX_REFUND_DONE,
                    payment.getBizType(), payment.getBizId(), payment.getPaymentId(),
                    refund.getRefundId());
            return null;
        });
        sendRefundDoneNotice(payment, refund);
    }

    /** 退款成功通知付款人：短事务已提交后直接发送，失败只记录，不影响结算。 */
    private void sendRefundDoneNotice(PaymentRow payment, RefundRow refund) {
        try {
            boolean sent = smsClient.sendRefundDone(payment.getPayerPhone(), refund.getAmount(),
                    refund.getRefundNo(), refund.getRefundId());
            if (!sent) {
                log.warn("退款完成通知未送达 refundNo={}", refund.getRefundNo());
            }
        } catch (RuntimeException e) {
            log.warn("退款完成通知发送异常 refundNo={}: {}", refund.getRefundNo(), e.getMessage());
        }
    }

    private static int refundSourceOf(int bizType) {
        if (bizType == BIZ_TYPE_WAYBILL_CANCEL) {
            return REFUND_SOURCE_CANCEL;
        }
        if (bizType == BIZ_TYPE_WAYBILL) {
            return REFUND_SOURCE_RETURN;
        }
        return REFUND_SOURCE_MANUAL;
    }

    private static String refundReasonOf(PaymentRow payment, int bizType) {
        if (payment.getPaidBizKey() == null) {
            return "重复支付退款";
        }
        return bizType == BIZ_TYPE_WAYBILL_CANCEL ? "运单取消" : "运单退回";
    }
}
