package me.feseis.fish.logistics.client;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.support.LogMask;
import me.feseis.fish.payment.api.PaymentApiPaths;
import me.feseis.fish.payment.api.dto.BizTerminatedReqDTO;
import me.feseis.fish.payment.api.dto.ClaimPayoutReqDTO;
import me.feseis.fish.payment.api.dto.ClaimPayoutRespDTO;
import me.feseis.fish.payment.api.dto.PaymentCreateReqDTO;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * 建寄付支付单。下单与建单同事务，调用失败整笔回滚，避免出现没有支付单的待揽收运单。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentClient {

    private final RestClient paymentRestClient;
    private final tools.jackson.databind.ObjectMapper objectMapper;

    public void createOrder(int bizType,
                            String bizId,
                            BigDecimal amount,
                            int payChannel,
                            int payMethod,
                            String payerAccountId,
                            String payerPhone) {
        try {
            paymentRestClient.post()
                    .uri(PaymentApiPaths.CREATE_INTERNAL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new PaymentCreateReqDTO(bizType, bizId, amount, payChannel, payMethod,
                            payerAccountId, payerPhone))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
                            })
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("支付单创建失败 bizId={}: {}", bizId, e.getMessage());
            throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
        }
    }

    /** 查询寄件人是否有未结清欠费；调用失败按无欠费处理（fail-open），不阻断下单。 */
    public boolean hasArrears(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        try {
            String body = paymentRestClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/payment/arrears")
                            .queryParam("phone", phone).build())
                    .retrieve()
                    .body(String.class);
            if (body == null || body.isBlank()) {
                return false;
            }
            return objectMapper.readTree(body).size() > 0;
        } catch (Exception e) {
            log.warn("欠费查询失败，按无欠费处理 phone={}: {}", LogMask.maskPhone(phone), e.getMessage());
            return false;
        }
    }

    /** 理赔赔付：调用支付服务生成赔付单，按理赔单号幂等。 */
    public ClaimPayoutRespDTO payoutClaim(String claimId, String claimNo,
                                           String waybillId, BigDecimal amount) {
        try {
            ClaimPayoutRespDTO resp = paymentRestClient.post()
                    .uri(PaymentApiPaths.CLAIM_PAYOUT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ClaimPayoutReqDTO(claimId, claimNo, waybillId, amount))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, response) -> {
                                throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
                            })
                    .body(ClaimPayoutRespDTO.class);
            if (resp == null) {
                throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
            }
            return resp;
        } catch (RestClientException e) {
            log.warn("理赔赔付调用失败 claimId={}: {}", claimId, e.getMessage());
            throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
        }
    }

    /** 支付超时补偿：先让支付服务关闭该运单下待支付单，返回结果供物流决定是否取消。 */
    public TimeoutCloseResult closeTimeoutPayment(String waybillId) {
        try {
            TimeoutCloseResult resp = paymentRestClient.post()
                    .uri("/payment/internal/waybills/{waybillId}/timeout-close", waybillId)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, response) -> {
                                throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
                            })
                    .body(TimeoutCloseResult.class);
            return resp == null ? new TimeoutCloseResult(false, false, false) : resp;
        } catch (RestClientException e) {
            log.warn("支付超时关单调用失败 waybillId={}: {}", waybillId, e.getMessage());
            throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
        }
    }

    /** 支付超时关单结果：found 是否有支付单，paid 是否已支付，closed 本次是否发生关闭。 */
    public record TimeoutCloseResult(boolean found, boolean paid, boolean closed) {
    }

    /** 业务终止事件：通知支付服务关闭待支付单或建全额退款。 */
    public void notifyBizTerminated(String waybillId,
                                    Integer bizType,
                                    String bizId,
                                    Long eventOutboxId) {
        try {
            paymentRestClient.post()
                    .uri(PaymentApiPaths.BIZ_TERMINATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BizTerminatedReqDTO(waybillId, bizType, bizId, eventOutboxId))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
                            })
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("业务终止事件投递失败 waybillId={}: {}", waybillId, e.getMessage());
            throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE);
        }
    }
}
