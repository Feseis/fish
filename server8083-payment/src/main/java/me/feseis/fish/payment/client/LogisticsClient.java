package me.feseis.fish.payment.client;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 调 logistics 内部接口。用于支付状态回写、退款完成与到付超时报备。
 * X-Internal-Token 由 RestClient 默认头统一注入。
 */
@Component
@RequiredArgsConstructor
public class LogisticsClient {

    private static final String MARK_PAID = "/logistics/internal/waybills/paid";
    private static final String PAYMENT_TIMEOUT = "/logistics/internal/waybills/payment-timeout";
    private static final String REFUND_DONE = "/logistics/internal/waybills/refund-done";
    private static final String COLLECT_TIMEOUT = "/logistics/internal/waybills/collect-timeout";

    private final RestClient logisticsRestClient;

    /** 回写运单已支付。重复调用由 logistics 侧条件更新保证幂等。 */
    public void markWaybillPaid(String waybillId) {
        post(MARK_PAID, waybillId);
    }

    /** 支付单已超时关闭，通知物流取消未支付运单。重复投递由物流侧幂等处理。 */
    public void notifyPaymentTimeout(String waybillId) {
        post(PAYMENT_TIMEOUT, waybillId);
    }

    /** 退款完成，通知物流更新运单退款状态。重复投递由物流侧幂等处理。 */
    public void markRefundDone(String waybillId) {
        post(REFUND_DONE, waybillId);
    }

    /** 到付催付用尽，通知物流运单进入超时待介入。重复投递由物流侧幂等处理。 */
    public void notifyCollectTimeout(String waybillId) {
        post(COLLECT_TIMEOUT, waybillId);
    }

    private void post(String path, String waybillId) {
        this.logisticsRestClient.post()
                .uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("waybillId", waybillId))
                .retrieve()
                .toBodilessEntity();
    }
}
