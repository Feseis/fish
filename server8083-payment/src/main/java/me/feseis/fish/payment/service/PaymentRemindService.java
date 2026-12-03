package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.PaymentSmsClient;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.PaymentReminderMapper;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 到付催付与退回运费欠费催收，短信走 sms-server。
 * 到付每 8 小时一次共 6 次；欠费在关闭后第 1/3/7 天各一次。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentRemindService {

    private static final int REMIND_TYPE_COLLECT = 1;
    private static final int REMIND_TYPE_ARREARS = 2;
    private static final int CHANNEL_SMS = 1;
    private static final int RESULT_OK = 1;
    private static final int RESULT_FAIL = 2;
    private static final int MAX_COLLECT = 6;
    private static final int COLLECT_INTERVAL_HOURS = 8;

    private static final String TEMPLATE_PAY_REMIND = "PAY_REMIND";
    private static final String TEMPLATE_PAY_FINAL = "PAY_REMIND_FINAL";
    private static final String TEMPLATE_ARREARS = "ARREARS_REMIND";

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_COLLECT_TIMEOUT = 1;

    private static final DateTimeFormatter EXPIRE_FORMAT =
            DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final PaymentMapper paymentMapper;
    private final PaymentReminderMapper reminderMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final PaymentSmsClient smsClient;

    /** 每 8 小时一次，共 6 次；第 6 次后置超时待介入并写到付超时报备。 */
    @Transactional
    public int remindDue(int limit) {
        LocalDateTime now = LocalDateTime.now();
        List<PaymentRow> rows = paymentMapper.findDueReminders(now, limit);
        int sent = 0;
        for (PaymentRow row : rows) {
            int next = (row.getRemindCount() == null ? 0 : row.getRemindCount()) + 1;
            boolean finalRemind = next >= MAX_COLLECT;
            if (finalRemind && paymentMapper.incrementRemindCount(row.getPaymentId()) == 0) {
                log.info("到付催付第 {} 次已被并发处理，跳过 paymentId={}", next, row.getPaymentId());
                continue;
            }
            boolean ok = smsClient.send(phoneOf(row),
                    finalRemind ? TEMPLATE_PAY_FINAL : TEMPLATE_PAY_REMIND,
                    finalRemind
                            ? List.of(row.getPaymentNo(), amountOf(row))
                            : List.of(row.getPaymentNo(), amountOf(row),
                                    expireOf(row), payLink(row)),
                    row.getPaymentId());

            if (finalRemind) {
                paymentMapper.markRemindExhausted(row.getPaymentId());
                outboxMapper.insert(eventId(EVENT_COLLECT_TIMEOUT, row, row.getPaymentId()),
                        TARGET_LOGISTICS, EVENT_COLLECT_TIMEOUT,
                        row.getBizType(), row.getBizId(), row.getPaymentId(), null);
            } else {
                paymentMapper.markReminded(row.getPaymentId(),
                        now.plusHours(COLLECT_INTERVAL_HOURS));
            }
            reminderMapper.insert(row.getPaymentId(), REMIND_TYPE_COLLECT, next,
                    CHANNEL_SMS, phoneOf(row), ok ? RESULT_OK : RESULT_FAIL,
                    ok ? null : "短信发送失败");
            log.info("到付催付第 {} 次 paymentId={} phone={} sent={}",
                    next, row.getPaymentId(), phoneOf(row), ok);
            sent++;
        }
        return sent;
    }

    /** 退回运费关闭后第 1/3/7 天各催收一次，按 (payment, type, no) 判重。 */
    @Transactional
    public int remindArrears(int limit) {
        LocalDateTime now = LocalDateTime.now();
        int sent = 0;
        for (PaymentRow row : paymentMapper.listArrearsForRemind(now.minusDays(1), limit)) {
            if (row.getClosedAt() == null) {
                continue;
            }
            long days = ChronoUnit.DAYS.between(row.getClosedAt(), now);
            int no = days >= 7 ? 3 : days >= 3 ? 2 : 1;
            if (reminderMapper.exists(row.getPaymentId(), REMIND_TYPE_ARREARS, no) > 0) {
                continue;
            }
            boolean ok = smsClient.send(phoneOf(row), TEMPLATE_ARREARS,
                    List.of(row.getPaymentNo(), amountOf(row), payLink(row)),
                    row.getPaymentId());
            reminderMapper.insert(row.getPaymentId(), REMIND_TYPE_ARREARS, no,
                    CHANNEL_SMS, phoneOf(row), ok ? RESULT_OK : RESULT_FAIL,
                    ok ? null : "短信发送失败");
            log.info("欠费催收第 {} 次 paymentId={} phone={} sent={}",
                    no, row.getPaymentId(), phoneOf(row), ok);
            sent++;
        }
        return sent;
    }

    private static String phoneOf(PaymentRow row) {
        return row.getPayerPhone() == null ? "" : row.getPayerPhone();
    }

    private static String amountOf(PaymentRow row) {
        return row.getAmount() == null ? "0.00" : row.getAmount().toPlainString();
    }

    private static String expireOf(PaymentRow row) {
        return row.getExpireAt() == null ? "" : EXPIRE_FORMAT.format(row.getExpireAt());
    }

    /** 支付链接：有 pay_token 用 token，否则用支付单号，避免短信为空。 */
    private static String payLink(PaymentRow row) {
        String code = row.getPayToken() == null || row.getPayToken().isBlank()
                ? row.getPaymentNo() : row.getPayToken();
        return "https://fish.local/pay/" + code;
    }

    private static String eventId(int eventType, PaymentRow row, String relatedId) {
        return eventType + ":" + row.getBizType() + ":" + row.getBizId() + ":" + relatedId;
    }
}
