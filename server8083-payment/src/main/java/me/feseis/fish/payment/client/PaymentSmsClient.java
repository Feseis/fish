package me.feseis.fish.payment.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.contract.ServiceCode;
import me.feseis.fish.sms.api.SmsApiPaths;
import me.feseis.fish.sms.api.dto.SmsSendReqDTO;
import me.feseis.fish.sms.api.dto.SmsSendRespDTO;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 支付短信：到付催付、欠费催收、支付成功与退款完成通知、Outbox 放弃告警。
 * 调用失败只记录并返回 false，由调用方决定是否写失败原因。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentSmsClient {

    private static final int BIZ_TYPE_PAYMENT = 3;
    private static final int RESULT_SUCCESS = 1;

    private static final String TEMPLATE_PAY_SUCCESS = "PAY_SUCCESS_NOTICE";
    private static final String TEMPLATE_REFUND_DONE = "REFUND_DONE_NOTICE";

    private final RestClient smsRestClient;

    /** 支付成功通知，参数顺序 amount, paymentNo 与 sms 模板一致。 */
    public boolean sendPaySuccess(String phone, BigDecimal amount, String paymentNo, String paymentId) {
        return send(phone, TEMPLATE_PAY_SUCCESS, List.of(formatAmount(amount), paymentNo), paymentId);
    }

    /** 退款完成通知，参数顺序 amount, refundNo 与 sms 模板一致。 */
    public boolean sendRefundDone(String phone, BigDecimal amount, String refundNo, String refundId) {
        return send(phone, TEMPLATE_REFUND_DONE, List.of(formatAmount(amount), refundNo), refundId);
    }

    private static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public boolean send(String phone, String templateCode, List<String> params, String bizId) {
        if (phone == null || phone.isBlank()) {
            log.warn("支付短信跳过：手机号为空 template={} bizId={}", templateCode, bizId);
            return false;
        }
        SmsSendReqDTO body = new SmsSendReqDTO(
                UUID.randomUUID().toString(),
                templateCode,
                phone,
                ServiceCode.PAYMENT,
                BIZ_TYPE_PAYMENT,
                bizId,
                params);
        try {
            SmsSendRespDTO resp = smsRestClient.post()
                    .uri(SmsApiPaths.SEND)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(SmsSendRespDTO.class);
            boolean ok = resp != null && Integer.valueOf(RESULT_SUCCESS).equals(resp.result());
            if (!ok) {
                log.warn("支付短信投递失败 template={} phone={} reason={}",
                        templateCode, phone, resp == null ? "空响应" : resp.failReason());
            }
            return ok;
        } catch (Exception e) {
            log.warn("支付短信调用失败 template={} phone={} reason={}",
                    templateCode, phone, e.getMessage());
            return false;
        }
    }
}
