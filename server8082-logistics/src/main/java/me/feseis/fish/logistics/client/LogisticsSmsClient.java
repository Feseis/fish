package me.feseis.fish.logistics.client;

import java.util.List;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.contract.ServiceCode;
import me.feseis.fish.sms.api.SmsApiPaths;
import me.feseis.fish.sms.api.dto.SmsSendReqDTO;
import me.feseis.fish.logistics.support.LogMask;
import me.feseis.fish.sms.api.dto.SmsSendRespDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 业务短信：签收、代收、收件码与丢失通知。
 * 旁路通知，失败只记日志，不影响主事务；投递异步执行，不阻塞业务接口。
 */
@Slf4j
@Component
public class LogisticsSmsClient {

    private static final String TEMPLATE_SIGN_NOTICE = "SIGN_NOTICE";
    private static final String TEMPLATE_PROXY_SIGN_NOTICE = "PROXY_SIGN_NOTICE";
    private static final String TEMPLATE_RECEIVER_CODE = "RECEIVER_CODE";
    private static final String TEMPLATE_LOST_NOTICE = "LOST_NOTICE";
    private static final String TEMPLATE_CLAIM_SUBMITTED_NOTICE = "CLAIM_SUBMITTED_NOTICE";
    private static final String TEMPLATE_CLAIM_APPROVED_NOTICE = "CLAIM_APPROVED_NOTICE";
    private static final String TEMPLATE_CLAIM_PAID_NOTICE = "CLAIM_PAID_NOTICE";
    private static final String TEMPLATE_CLAIM_REJECTED_NOTICE = "CLAIM_REJECTED_NOTICE";
    private static final String TEMPLATE_PICKUP_NOTICE = "PICKUP_NOTICE";
    private static final String TEMPLATE_DELIVERY_FAIL_NOTICE = "DELIVERY_FAIL_NOTICE";
    private static final String TEMPLATE_RETURN_SIGN_NOTICE = "RETURN_SIGN_NOTICE";
    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int RESULT_SUCCESS = 1;

    private final RestClient smsRestClient;
    private final TaskExecutor smsTaskExecutor;

    public LogisticsSmsClient(RestClient smsRestClient,
                              @Qualifier("smsTaskExecutor") TaskExecutor smsTaskExecutor) {
        this.smsRestClient = smsRestClient;
        this.smsTaskExecutor = smsTaskExecutor;
    }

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

    /** 登记丢件后通知寄件人，引导其到 App 售后申请理赔。 */
    public void sendLostNotice(String phone, String waybillNo, String waybillId) {
        send(phone, TEMPLATE_LOST_NOTICE, List.of(waybillNo), waybillId);
    }

    /** 理赔申请受理：告知寄件人理赔单号。 */
    public void sendClaimSubmittedNotice(String phone, String waybillNo, String claimNo,
                                         String waybillId) {
        send(phone, TEMPLATE_CLAIM_SUBMITTED_NOTICE, List.of(waybillNo, claimNo), waybillId);
    }

    /** 理赔审核通过：amount 为已格式化的两位小数字符串。 */
    public void sendClaimApprovedNotice(String phone, String waybillNo, String amount,
                                        String waybillId) {
        send(phone, TEMPLATE_CLAIM_APPROVED_NOTICE, List.of(waybillNo, amount), waybillId);
    }

    /** 理赔已赔付：amount 为已格式化的两位小数字符串。 */
    public void sendClaimPaidNotice(String phone, String waybillNo, String amount,
                                    String payoutNo, String waybillId) {
        send(phone, TEMPLATE_CLAIM_PAID_NOTICE, List.of(waybillNo, amount, payoutNo), waybillId);
    }

    /** 理赔驳回：携带驳回原因。 */
    public void sendClaimRejectedNotice(String phone, String waybillNo, String reason,
                                        String waybillId) {
        send(phone, TEMPLATE_CLAIM_REJECTED_NOTICE, List.of(waybillNo, reason), waybillId);
    }

    /** 揽收成功通知寄件人。 */
    public void sendPickupNotice(String phone, String waybillNo, String waybillId) {
        send(phone, TEMPLATE_PICKUP_NOTICE, List.of(waybillNo), waybillId);
    }

    /** 派送失败通知：正向派送发收件人，退回派送发寄件人。 */
    public void sendDeliveryFailNotice(String phone, String waybillNo, String waybillId) {
        send(phone, TEMPLATE_DELIVERY_FAIL_NOTICE, List.of(waybillNo), waybillId);
    }

    /** 退回件签收通知寄件人。 */
    public void sendReturnSignNotice(String phone, String waybillNo, String waybillId) {
        send(phone, TEMPLATE_RETURN_SIGN_NOTICE, List.of(waybillNo), waybillId);
    }

    private void send(String phone, String templateCode, List<String> params, String waybillId) {
        if (phone == null || phone.isBlank()) {
            log.warn("签收短信跳过：手机号为空 waybillId={} template={}", waybillId, templateCode);
            return;
        }
        try {
            this.smsTaskExecutor.execute(
                    () -> this.sendNow(phone, templateCode, params, waybillId));
        } catch (TaskRejectedException e) {
            log.warn("短信队列已满，跳过 waybillId={} template={}", waybillId, templateCode);
        }
    }

    private void sendNow(String phone, String templateCode, List<String> params, String waybillId) {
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
