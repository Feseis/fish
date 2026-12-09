package me.feseis.fish.sms.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.sms.config.properties.SmsProperties;
import me.feseis.fish.sms.enums.SmsTemplate;
import me.feseis.fish.sms.exp.BizException;
import me.feseis.fish.sms.exp.ErrorCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * 走 fish-pbox 的短信投递：POST /sms/send-api。
 * pbox 按 apiCode 识别特殊发送方，请求体不再携带 senderPhone 或 messageType。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PboxClient {

    private final RestClient pboxRestClient;
    private final SmsProperties props;

    public void send(String phone, String content, SmsTemplate.Business business) {
        PboxSendRequest body = new PboxSendRequest(
                props.pbox().apiCode(),
                phone,
                content,
                business.code(),
                business.name());
        try {
            pboxRestClient.post()
                    .uri("/sms/send-api")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("pbox 投递失败 phone={} reason={}", maskPhone(phone), e.getMessage());
            throw BizException.of(ErrorCode.SMS_SEND_FAILED, e.getMessage());
        }
    }

    /** 查询手机号是否在沙盒登记。pbox 返回 200 + registered，不区分 404。 */
    public boolean exists(String phone) {
        PboxPhoneExistsResponse response;
        try {
            response = pboxRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sms/phones/exists")
                            .queryParam("phone", phone)
                            .build())
                    .retrieve()
                    .body(PboxPhoneExistsResponse.class);
        } catch (RestClientException e) {
            log.warn("pbox 手机号查询失败 phone={} reason={}", maskPhone(phone), e.getMessage());
            throw BizException.of(ErrorCode.SMS_SEND_FAILED, e.getMessage());
        }
        return response != null && Boolean.TRUE.equals(response.registered());
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "****";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    public record PboxSendRequest(
            String apiCode,
            String receiverPhone,
            String content,
            String businessCode,
            String businessName
    ) {
    }

    public record PboxPhoneExistsResponse(
            String phone,
            Boolean registered
    ) {
    }
}
