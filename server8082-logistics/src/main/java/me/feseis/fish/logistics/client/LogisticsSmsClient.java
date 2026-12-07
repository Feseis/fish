package me.feseis.fish.logistics.client;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.contract.ServiceCode;
import me.feseis.fish.sms.api.SmsApiPaths;
import me.feseis.fish.sms.api.dto.SmsSendReqDTO;
import me.feseis.fish.logistics.support.LogMask;
import me.feseis.fish.sms.api.dto.SmsSendRespDTO;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 签收短信：寄件人固定一条已签收，他人代收时再给收件人一条代收通知。
 * 旁路通知，失败只记日志，不影响签收事务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogisticsSmsClient {

    private static final String TEMPLATE_SIGN_NOTICE = "SIGN_NOTICE";
    private static final String TEMPLATE_PROXY_SIGN_NOTICE = "PROXY_SIGN_NOTICE";
    private static final String TEMPLATE_RECEIVER_CODE = "RECEIVER_CODE";
    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int RESULT_SUCCESS = 1;

    private final RestClient smsRestClient;

    public void sendSignNotice(String phone, String waybillNo, String waybillId) {
        send(phone, TEMPLATE_SIGN_NOTICE, List.of(waybillNo), waybillId);
    }

    public void sendProxySignNotice(String phone, String waybillNo, String signName,
                                    String waybillId) {
        send(phone, TEMPLATE_PROXY_SIGN_NOTICE, List.of(waybillNo, signName), waybillId);
    }

    /** 派送任务开始时把收件码发给收件人，避免快递员自证。 */
    public void sendReceiverCode(String phone, String waybillNo, String receiverCode,
                                 String waybillId) {
        send(phone, TEMPLATE_RECEIVER_CODE, List.of(waybillNo, receiverCode), waybillId);
    }

    private void send(String phone, String templateCode, List<String> params, String waybillId) {
        if (phone == null || phone.isBlank()) {
            log.warn("签收短信跳过：手机号为空 waybillId={} template={}", waybillId, templateCode);
            return;
        }
        SmsSendReqDTO body = new SmsSendReqDTO(
                UUID.randomUUID().toString(),
                templateCode,
                phone,
                ServiceCode.LOGISTICS,
                BIZ_TYPE_WAYBILL,
                waybillId,
                params);
        try {
            SmsSendRespDTO resp = smsRestClient.post()
                    .uri(SmsApiPaths.SEND)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(SmsSendRespDTO.class);
            if (resp == null || !Integer.valueOf(RESULT_SUCCESS).equals(resp.result())) {
                log.warn("签收短信投递失败 waybillId={} template={} phone={} reason={}",
                        waybillId, templateCode, LogMask.maskPhone(phone),
                        resp == null ? "空响应" : resp.failReason());
            }
        } catch (Exception e) {
            log.warn("签收短信调用失败 waybillId={} template={} phone={} reason={}",
                    waybillId, templateCode, LogMask.maskPhone(phone), e.getMessage());
        }
    }
}
