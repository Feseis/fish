package me.feseis.fish.payment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.payment.client.AlipayClient;
import me.feseis.fish.payment.client.AlipayResult;
import me.feseis.fish.payment.exp.BizException;
import me.feseis.fish.payment.exp.ErrorCode;
import me.feseis.fish.payment.mapper.model.PaymentRow;
import org.springframework.stereotype.Service;

/**
 * 支付宝沙箱渠道适配：生成二维码、主动查单。入账逻辑在 PaymentPaidService。
 * 这里只负责渠道调用，不写库，避免把 HTTP 包在本地事务里。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayPaymentService {

    private static final String TRADE_SUCCESS = "TRADE_SUCCESS";
    private static final String TRADE_FINISHED = "TRADE_FINISHED";
    private static final String SUB_CODE_NOT_EXIST = "TRADE_NOT_EXIST";

    private final AlipayClient alipayClient;
    private final PaymentPaidService paymentPaidService;

    public boolean isConfigured() {
        return alipayClient.isConfigured();
    }

    /** 生成二维码并返回 qr_code 内容，落库由调用方在渠道成功后的短事务里完成。 */
    public String precreate(PaymentRow row, int timeoutMinutes) {
        AlipayResult result = alipayClient.precreate(row.getPaymentNo(), row.getAmount(),
                "飞鱼速递 " + row.getPaymentNo(), Math.max(1, timeoutMinutes));
        if (!result.success() || result.qrCode() == null || result.qrCode().isBlank()) {
            throw BizException.of(ErrorCode.CHANNEL_ERROR, result.message());
        }
        return result.qrCode();
    }

    /** 主动查单；已支付且金额一致则入账。用户还没扫码时支付宝返回 TRADE_NOT_EXIST，属正常中间态。 */
    public void sync(PaymentRow row) {
        AlipayResult result = alipayClient.query(row.getPaymentNo());
        if (!result.success()) {
            if (result.subCode() != null && result.subCode().contains(SUB_CODE_NOT_EXIST)) {
                return;
            }
            throw BizException.of(ErrorCode.CHANNEL_ERROR, result.message());
        }
        if (!isTradeSuccess(result.tradeStatus())) {
            return;
        }
        if (!amountMatches(result.totalAmount(), row.getAmount())) {
            log.error("渠道金额与本地不一致，拒绝入账 paymentNo={} channel={} local={}",
                    row.getPaymentNo(), result.totalAmount(), row.getAmount());
            throw BizException.of(ErrorCode.CHANNEL_ERROR, "渠道金额与本地不一致，拒绝入账");
        }
        paymentPaidService.applyPaid(row.getPaymentId(), result.tradeNo(), LocalDateTime.now());
    }

    public static boolean isTradeSuccess(String tradeStatus) {
        return TRADE_SUCCESS.equals(tradeStatus) || TRADE_FINISHED.equals(tradeStatus);
    }

    /** App 支付订单串，供客户端 SDK 拉起支付宝。 */
    public String appPay(PaymentRow row, int timeoutMinutes) {
        if (!alipayClient.isConfigured()) {
            throw BizException.of(ErrorCode.CHANNEL_NOT_SUPPORTED, "支付宝沙箱未配置");
        }
        return alipayClient.appPay(row.getPaymentNo(), row.getAmount(),
                "飞鱼速递 " + row.getPaymentNo(), Math.max(1, timeoutMinutes));
    }

    /** 关闭未支付交易。交易已不存在也视为关闭成功，便于换渠道幂等。 */
    public void closeTrade(String paymentNo) {
        AlipayResult result = alipayClient.closeTrade(paymentNo);
        if (result.success()) {
            return;
        }
        if (result.subCode() != null
                && result.subCode().toUpperCase().contains(SUB_CODE_NOT_EXIST)) {
            return;
        }
        throw BizException.of(ErrorCode.CHANNEL_ERROR, result.message());
    }

    /** 渠道全额退款；成功以支付宝 code=10000 为准。 */
    public boolean refund(String paymentNo, String refundNo, BigDecimal amount) {
        AlipayResult result = alipayClient.refund(paymentNo, refundNo, amount);
        if (!result.success()) {
            throw BizException.of(ErrorCode.CHANNEL_ERROR, result.message());
        }
        return true;
    }

    private static boolean amountMatches(String channelAmount, BigDecimal localAmount) {
        if (channelAmount == null || channelAmount.isBlank() || localAmount == null) {
            return false;
        }
        try {
            return new BigDecimal(channelAmount).compareTo(localAmount) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
