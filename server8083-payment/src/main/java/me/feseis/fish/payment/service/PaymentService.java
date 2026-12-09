package me.feseis.fish.payment.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.api.dto.PaymentCreateReqDTO;
import me.feseis.fish.payment.support.PaymentNoGenerator;
import me.feseis.fish.payment.vo.PaymentRespVO;
import me.feseis.fish.payment.exp.BizException;
import me.feseis.fish.payment.exp.ErrorCode;
import me.feseis.fish.payment.mapper.PaymentMapper;
import me.feseis.fish.payment.mapper.PaymentOutboxMapper;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 支付单建单、查询、模拟支付、渠道查单、关闭。
 * 渠道 HTTP 一律在本地事务外执行：先落本地单，渠道成功后再短事务回写渠道结果。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final int CHANNEL_MOCK = 1;
    private static final int CHANNEL_ALIPAY = 2;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_PAID = 2;
    private static final int STATUS_FAILED = 3;
    private static final int STATUS_CLOSED = 4;

    private static final int PAY_METHOD_PREPAID = 1;
    private static final int PAY_METHOD_COLLECT = 2;
    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int BIZ_TYPE_RETURN_FEE = 5;
    private static final int ARREARS_TTL_HOURS = 48;

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_PAYMENT_SUCCESS = 3;
    private static final int EVENT_PAYMENT_TIMEOUT = 4;

    /** 寄付支付单有效期：用户窗口 30 分钟，加 5 分钟确认缓冲。 */
    private static final Duration PREPAID_TTL = Duration.ofMinutes(35);
    private static final Duration USER_PAY_TTL = Duration.ofMinutes(30);
    private static final Duration COLLECT_TTL = Duration.ofHours(48);

    private static final SecureRandom RANDOM = new SecureRandom();

    private final PaymentMapper paymentMapper;
    private final PaymentOutboxMapper outboxMapper;
    private final PaymentNoGenerator paymentNoGenerator;
    private final AlipayPaymentService alipayPaymentService;
    private final PaymentPaidService paymentPaidService;
    private final TransactionTemplate transactionTemplate;

    public PaymentRespVO create(PaymentCreateReqDTO req) {
        return createOrder(req, true);
    }

    /** @param reuseActive true 时复用同业务未终结单。 */
    private PaymentRespVO createOrder(PaymentCreateReqDTO req, boolean reuseActive) {
        if (req.amount() == null || req.amount().signum() <= 0) {
            throw BizException.of(ErrorCode.PAYMENT_AMOUNT_INVALID);
        }
        validateChannel(req.payChannel());

        if (reuseActive) {
            List<PaymentRow> active = paymentMapper.findActiveByBiz(req.bizType(), req.bizId());
            if (!active.isEmpty()) {
                return toResponse(active.get(0));
            }
        }

        PaymentRow row = buildOrderRow(req, STATUS_PENDING);
        try {
            insertOrder(row);
        } catch (DuplicateKeyException e) {
            // uk_active_biz：并发建单或已有活跃单，回查返回，不向前端抛 500
            List<PaymentRow> active = paymentMapper.findActiveByBiz(req.bizType(), req.bizId());
            if (!active.isEmpty()) {
                return toResponse(active.get(0));
            }
            throw e;
        }

        if (Integer.valueOf(CHANNEL_ALIPAY).equals(req.payChannel())) {
            precreateOrClose(row);
        }

        return toResponse(paymentMapper.findById(row.getPaymentId())
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    /** 构造待落库支付单，payment_no 由 insertOrder 在事务内生成。 */
    private static PaymentRow buildOrderRow(PaymentCreateReqDTO req, int status) {
        PaymentRow row = new PaymentRow();
        row.setPaymentId(UUID.randomUUID().toString());
        row.setBizType(req.bizType());
        row.setBizId(req.bizId());

        boolean anonymous = req.payerAccountId() == null || req.payerAccountId().isBlank();
        row.setPayerType(anonymous ? 2 : 1);
        row.setPayerAccountId(anonymous ? null : req.payerAccountId());
        row.setPayerPhone(req.payerPhone());

        row.setAmount(req.amount());
        row.setPayChannel(req.payChannel());
        int payMethod = req.payMethod() == null ? PAY_METHOD_PREPAID : req.payMethod();
        row.setPayMethod(payMethod);
        row.setStatus(status);
        row.setPayToken(anonymous ? newToken() : null);
        LocalDateTime now = LocalDateTime.now();
        row.setExpireAt(now.plus(ttl(payMethod)));
        if (Integer.valueOf(PAY_METHOD_COLLECT).equals(payMethod)) {
            row.setNextRemindAt(now.plusHours(8));
        }
        return row;
    }

    private void insertOrder(PaymentRow row) {
        transactionTemplate.execute(tx -> {
            row.setPaymentNo(paymentNoGenerator.next());
            paymentMapper.insert(row);
            return null;
        });
    }

    /** 渠道预下单：二维码在事务外获取，成功后再短事务回写；失败关闭本地单。 */
    private void precreateOrClose(PaymentRow row) {
        int payMethod = row.getPayMethod() == null ? PAY_METHOD_PREPAID : row.getPayMethod();
        int timeoutMinutes = Integer.valueOf(PAY_METHOD_COLLECT).equals(payMethod)
                ? (int) COLLECT_TTL.toMinutes() : (int) USER_PAY_TTL.toMinutes();
        try {
            String qrCode = alipayPaymentService.precreate(row, timeoutMinutes);
            transactionTemplate.execute(tx -> {
                paymentMapper.updateChannelPayUrl(row.getPaymentId(), qrCode);
                return null;
            });
        } catch (RuntimeException e) {
            // 渠道未建成功：关闭本地单，避免同业务复用一张没有二维码的待支付单
            closeQuietly(row.getPaymentId());
            throw e;
        }
    }

    private void closeQuietly(String paymentId) {
        try {
            transactionTemplate.execute(tx ->
                    paymentMapper.close(paymentId, LocalDateTime.now()));
        } catch (RuntimeException e) {
            log.warn("关闭支付单失败 paymentId={}: {}", paymentId, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public PaymentRespVO findById(String paymentId) {
        return toResponse(paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    @Transactional(readOnly = true)
    public List<PaymentRespVO> findByBiz(Integer bizType, String bizId) {
        return paymentMapper.findActiveByBiz(bizType, bizId).stream()
                .map(PaymentService::toResponse)
                .toList();
    }

    /**
     * 收银台切换渠道：先按目标渠道预下单，再在同一事务内关闭旧单并激活新单。
     * 新单先以临时非活跃状态（3）落库，避免与旧待支付单同时占用 uk_active_biz；
     * 旧单已被支付/关闭时关闭新单并返回冲突，保证同一业务不会双活。
     */
    public PaymentRespVO switchChannel(String paymentId, Integer payChannel) {
        validateChannel(payChannel);
        PaymentRow old = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (!Integer.valueOf(STATUS_PENDING).equals(old.getStatus())) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "只有待支付单可以切换渠道");
        }
        LocalDateTime now = LocalDateTime.now();
        if (userPayExpired(old, now)) {
            throw BizException.of(ErrorCode.PAYMENT_EXPIRED);
        }
        if (payChannel.equals(old.getPayChannel())) {
            return toResponse(old);
        }
        int payMethod = old.getPayMethod() == null ? PAY_METHOD_PREPAID : old.getPayMethod();

        PaymentRow created = buildOrderRow(new PaymentCreateReqDTO(
                old.getBizType(), old.getBizId(), old.getAmount(), payChannel, payMethod,
                old.getPayerAccountId(), old.getPayerPhone()), STATUS_FAILED);
        insertOrder(created);

        String payUrl = null;
        if (Integer.valueOf(CHANNEL_ALIPAY).equals(payChannel)) {
            int timeoutMinutes = Integer.valueOf(PAY_METHOD_COLLECT).equals(payMethod)
                    ? (int) COLLECT_TTL.toMinutes() : (int) USER_PAY_TTL.toMinutes();
            try {
                payUrl = alipayPaymentService.precreate(created, timeoutMinutes);
            } catch (RuntimeException e) {
                closeQuietly(created.getPaymentId());
                throw e;
            }
        }

        String channelPayUrl = payUrl;
        Boolean switched = transactionTemplate.execute(tx -> {
            if (paymentMapper.close(paymentId, LocalDateTime.now()) != 1) {
                // 旧单已被并发支付/关闭：关闭刚创建的临时单，返回冲突
                paymentMapper.close(created.getPaymentId(), LocalDateTime.now());
                return false;
            }
            if (paymentMapper.activatePending(created.getPaymentId(), channelPayUrl) != 1) {
                paymentMapper.close(created.getPaymentId(), LocalDateTime.now());
                return false;
            }
            return true;
        });
        if (!Boolean.TRUE.equals(switched)) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "支付单状态已变更，无法切换渠道");
        }

        if (Integer.valueOf(CHANNEL_ALIPAY).equals(old.getPayChannel())) {
            bestEffortCloseChannel(old);
        }
        return toResponse(paymentMapper.findById(created.getPaymentId())
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    /** 模拟支付成功。同业务已有成功单时，本单记为重复支付，不占用 paid_biz_key。 */
    public PaymentRespVO mockPay(String paymentId) {
        PaymentRow row = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (!Integer.valueOf(CHANNEL_MOCK).equals(row.getPayChannel())) {
            throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED, "该单不是模拟支付渠道");
        }

        LocalDateTime now = LocalDateTime.now();
        if (userPayExpired(row, now)) {
            throw BizException.of(ErrorCode.PAYMENT_EXPIRED);
        }
        if (expiredAndClosable(row, now)) {
            paymentMapper.close(paymentId, now);
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "支付单已过期");
        }

        boolean duplicate = paymentMapper.findActiveByBiz(row.getBizType(), row.getBizId()).stream()
                .anyMatch(item -> Integer.valueOf(STATUS_PAID).equals(item.getStatus())
                        && item.getPaidBizKey() != null
                        && !item.getPaymentId().equals(paymentId));

        boolean finalDuplicate = duplicate;
        int updated;
        try {
            // 状态流转与 outbox/退款单必须在同一事务内提交，避免“已支付但事件丢失”
            Integer affected = transactionTemplate.execute(tx -> {
                int changed = finalDuplicate
                        ? paymentMapper.markDuplicatePaid(paymentId, now)
                        : paymentMapper.mockPay(paymentId, now);
                if (changed != 1) {
                    return 0;
                }
                if (finalDuplicate) {
                    PaymentRow duplicated = paymentMapper.findById(paymentId)
                            .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
                    paymentPaidService.markDuplicateForRefund(duplicated,
                            "MOCK-T-" + duplicated.getPaymentNo());
                } else {
                    outboxMapper.insert(eventId(EVENT_PAYMENT_SUCCESS,
                                    row.getBizType(), row.getBizId(), paymentId),
                            TARGET_LOGISTICS, EVENT_PAYMENT_SUCCESS,
                            row.getBizType(), row.getBizId(), paymentId, null);
                }
                return 1;
            });
            updated = affected == null ? 0 : affected;
        } catch (DuplicateKeyException e) {
            // 并发撞 uk_paid_biz：新事务回查，本单已成功则幂等返回，否则按重复支付收口
            PaymentRow latest = paymentMapper.findById(paymentId)
                    .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
            if (Integer.valueOf(STATUS_PAID).equals(latest.getStatus())) {
                return toResponse(latest);
            }
            transactionTemplate.execute(tx -> {
                if (paymentMapper.markDuplicatePaid(paymentId, now) == 1) {
                    PaymentRow duplicated = paymentMapper.findById(paymentId)
                            .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
                    paymentPaidService.markDuplicateForRefund(duplicated,
                            "MOCK-T-" + duplicated.getPaymentNo());
                }
                return null;
            });
            return toResponse(paymentMapper.findById(paymentId)
                    .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
        }
        if (updated != 1) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "支付单当前状态不允许支付");
        }
        if (!finalDuplicate) {
            paymentPaidService.notifyPaySuccess(paymentId);
        }
        return toResponse(paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    /** App 支付订单串：只对待支付、未过用户窗口的支付宝单开放。 */
    public String appPay(String paymentId) {
        PaymentRow row = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (!Integer.valueOf(CHANNEL_ALIPAY).equals(row.getPayChannel())) {
            throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED, "该单不是支付宝渠道");
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(row.getStatus())) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "只有待支付单可以发起支付");
        }
        if (userPayExpired(row, LocalDateTime.now())) {
            throw BizException.of(ErrorCode.PAYMENT_EXPIRED);
        }
        int payMethod = row.getPayMethod() == null ? PAY_METHOD_PREPAID : row.getPayMethod();
        int timeoutMinutes = Integer.valueOf(PAY_METHOD_COLLECT).equals(payMethod)
                ? (int) COLLECT_TTL.toMinutes() : (int) USER_PAY_TTL.toMinutes();
        return alipayPaymentService.appPay(row, timeoutMinutes);
    }

    /** 支付宝主动查单。渠道未配置时直接拒绝。 */
    public PaymentRespVO syncFromChannel(String paymentId) {
        PaymentRow row = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (!Integer.valueOf(CHANNEL_ALIPAY).equals(row.getPayChannel())) {
            throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED, "该单不是支付宝渠道");
        }
        validateChannel(CHANNEL_ALIPAY);
        alipayPaymentService.sync(row);
        return toResponse(paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    public PaymentRespVO close(String paymentId) {
        PaymentRow row = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        int updated = paymentMapper.close(paymentId, LocalDateTime.now());
        if (updated != 1) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "支付单当前状态不允许关闭");
        }
        if (Integer.valueOf(CHANNEL_ALIPAY).equals(row.getPayChannel())) {
            bestEffortCloseChannel(row);
        }
        return toResponse(paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    /**
     * 定时任务：逐单关闭已过期的待支付/支付失败单。
     * 寄付单关闭时在同一事务写 payment_outbox(event_type=4)，由投递器通知物流收口。
     */
    public int closeExpired() {
        LocalDateTime now = LocalDateTime.now();
        List<PaymentRow> due = paymentMapper.listExpiredForClose(now, 100);
        int closed = 0;
        for (PaymentRow row : due) {
            boolean prepaidWaybill = Integer.valueOf(BIZ_TYPE_WAYBILL).equals(row.getBizType())
                    && !Integer.valueOf(PAY_METHOD_COLLECT).equals(row.getPayMethod());
            Boolean closedRow = transactionTemplate.execute(tx -> {
                if (paymentMapper.close(row.getPaymentId(), now) != 1) {
                    return false;
                }
                if (prepaidWaybill) {
                    outboxMapper.insert(
                            eventId(EVENT_PAYMENT_TIMEOUT, row.getBizType(), row.getBizId(), row.getPaymentId()),
                            TARGET_LOGISTICS, EVENT_PAYMENT_TIMEOUT,
                            row.getBizType(), row.getBizId(), row.getPaymentId(), null);
                }
                return true;
            });
            if (!Boolean.TRUE.equals(closedRow)) {
                continue;
            }
            closed++;
            if (Integer.valueOf(CHANNEL_ALIPAY).equals(row.getPayChannel())) {
                bestEffortCloseChannel(row);
            }
        }
        return closed;
    }

    /**
     * 内部接口：手工支付超时补偿时，先按运单关闭该业务下待支付/支付失败单，并补写 event_type=4。
     * 已支付返回 paid=true，物流侧据此跳过取消；重复调用时关闭与事件写入均幂等。
     */
    @Transactional
    public TimeoutCloseResult timeoutCloseByWaybill(String waybillId) {
        List<PaymentRow> rows = paymentMapper.findByBizAll(BIZ_TYPE_WAYBILL, waybillId);
        if (rows.isEmpty()) {
            return new TimeoutCloseResult(false, false, false);
        }
        boolean paid = rows.stream()
                .anyMatch(item -> Integer.valueOf(STATUS_PAID).equals(item.getStatus()));
        LocalDateTime now = LocalDateTime.now();
        int closed = 0;
        for (PaymentRow row : rows) {
            int status = row.getStatus() == null ? 0 : row.getStatus();
            if (!Integer.valueOf(STATUS_PENDING).equals(status)
                    && !Integer.valueOf(STATUS_FAILED).equals(status)) {
                continue;
            }
            if (paymentMapper.close(row.getPaymentId(), now) != 1) {
                continue;
            }
            closed++;
            boolean prepaid = !Integer.valueOf(PAY_METHOD_COLLECT).equals(row.getPayMethod());
            if (paid || !prepaid) {
                continue;
            }
            outboxMapper.insert(
                    eventId(EVENT_PAYMENT_TIMEOUT, row.getBizType(), row.getBizId(), row.getPaymentId()),
                    TARGET_LOGISTICS, EVENT_PAYMENT_TIMEOUT,
                    row.getBizType(), row.getBizId(), row.getPaymentId(), null);
        }
        return new TimeoutCloseResult(true, paid, closed > 0);
    }

    /** 支付超时关单结果：found 是否有支付单，paid 是否已支付，closed 本次是否发生关闭。 */
    public record TimeoutCloseResult(boolean found, boolean paid, boolean closed) {
    }

    /** 欠费列表：退回运费单关闭后，按寄件人手机号查询。 */
    @Transactional(readOnly = true)
    public List<PaymentRespVO> arrears(String phone) {
        if (phone == null || phone.isBlank()) {
            return List.of();
        }
        return paymentMapper.listArrearsByPhone(phone.trim()).stream()
                .map(PaymentService::toResponse)
                .toList();
    }

    /** 欠费结清：复活原退回运费单，有效期顺延 48 小时。 */
    @Transactional
    public PaymentRespVO settleArrears(String paymentId) {
        PaymentRow row = paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND));
        if (!Integer.valueOf(BIZ_TYPE_RETURN_FEE).equals(row.getBizType())
                || !Integer.valueOf(STATUS_CLOSED).equals(row.getStatus())) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "该支付单不是可结清的欠费");
        }
        int updated = paymentMapper.reopenArrears(paymentId,
                LocalDateTime.now().plusHours(ARREARS_TTL_HOURS), newToken());
        if (updated != 1) {
            throw BizException.of(ErrorCode.PAYMENT_STATUS_INVALID, "欠费单状态已变更");
        }
        return toResponse(paymentMapper.findById(paymentId)
                .orElseThrow(() -> BizException.of(ErrorCode.PAYMENT_NOT_FOUND)));
    }

    /** 本地关单已提交后再尝试关渠道；失败只记录差异，避免渠道异常阻断本地状态流转。 */
    private void bestEffortCloseChannel(PaymentRow row) {
        try {
            alipayPaymentService.closeTrade(row.getPaymentNo());
        } catch (RuntimeException e) {
            log.warn("渠道关闭失败，本地关单已生效 paymentNo={}: {}",
                    row.getPaymentNo(), e.getMessage());
        }
    }

    private static boolean expiredAndClosable(PaymentRow row, LocalDateTime now) {
        boolean closable = Integer.valueOf(STATUS_PENDING).equals(row.getStatus())
                || Integer.valueOf(STATUS_FAILED).equals(row.getStatus());
        return closable && !row.getExpireAt().isAfter(now);
    }

    /** 寄付单 30 分钟后停止受理新支付；到付不受此限制。 */
    private static boolean userPayExpired(PaymentRow row, LocalDateTime now) {
        if (Integer.valueOf(PAY_METHOD_COLLECT).equals(row.getPayMethod())) {
            return false;
        }
        return row.getCreatedAt() != null
                && !row.getCreatedAt().plus(USER_PAY_TTL).isAfter(now);
    }

    private static String eventId(int eventType, int bizType, String bizId, String relatedId) {
        return eventType + ":" + bizType + ":" + bizId + ":" + relatedId;
    }

    private void validateChannel(Integer payChannel) {
        if (Integer.valueOf(CHANNEL_MOCK).equals(payChannel)) {
            return;
        }
        if (Integer.valueOf(CHANNEL_ALIPAY).equals(payChannel)) {
            if (!alipayPaymentService.isConfigured()) {
                throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED, "支付宝沙箱未配置");
            }
            return;
        }
        throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED);
    }

    private static Duration ttl(Integer payMethod) {
        return Integer.valueOf(PAY_METHOD_COLLECT).equals(payMethod) ? COLLECT_TTL : PREPAID_TTL;
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static PaymentRespVO toResponse(PaymentRow row) {
        LocalDateTime now = LocalDateTime.now();
        boolean payable = Integer.valueOf(STATUS_PENDING).equals(row.getStatus())
                && !userPayExpired(row, now);
        String qrCode = payable ? row.getChannelPayUrl() : null;
        return new PaymentRespVO(
                row.getPaymentId(),
                row.getPaymentNo(),
                row.getBizType(),
                row.getBizId(),
                row.getAmount(),
                row.getPayChannel(),
                row.getStatus(),
                row.getPayToken(),
                qrCode,
                row.getPayRemark(),
                row.getExpireAt(),
                row.getPaidAt(),
                row.getClosedAt(),
                row.getCreatedAt(),
                payable);
    }
}
