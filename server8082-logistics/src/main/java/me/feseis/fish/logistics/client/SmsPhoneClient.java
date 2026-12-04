package me.feseis.fish.logistics.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.support.LogMask;
import me.feseis.fish.sms.api.SmsApiPaths;
import me.feseis.fish.sms.api.dto.PhoneExistsRespDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * 手机号短信可达性查询：号码是否在短信沙盒登记。
 * 与签收短信发送分开，供任何需要判断「短信能否送达」的业务复用。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmsPhoneClient {

    private final RestClient smsRestClient;

    /** 查询沙盒登记；服务不可用时抛 SMS_UNAVAILABLE，registered=false 属正常结果。 */
    public boolean registered(String phone) {
        PhoneExistsRespDTO resp;
        try {
            resp = smsRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(SmsApiPaths.PHONE_EXISTS)
                            .queryParam("phone", phone)
                            .build())
                    .retrieve()
                    .body(PhoneExistsRespDTO.class);
        } catch (RestClientException e) {
            log.warn("手机号沙盒查询失败 phone={} reason={}", LogMask.maskPhone(phone), e.getMessage());
            throw BizException.of(ErrorCode.SMS_UNAVAILABLE);
        }
        if (resp == null) {
            throw BizException.of(ErrorCode.SMS_UNAVAILABLE);
        }
        return Boolean.TRUE.equals(resp.registered());
    }
}
