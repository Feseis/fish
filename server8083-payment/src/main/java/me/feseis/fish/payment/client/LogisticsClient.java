package me.feseis.fish.payment.client;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 调 logistics 内部接口。用于支付成功后回写运单 pay_status。
 */
@Component
@RequiredArgsConstructor
public class LogisticsClient {

    private static final String MARK_PAID = "/logistics/internal/waybills/paid";

    private final RestClient logisticsRestClient;

    /** 回写运单已支付。重复调用由 logistics 侧条件更新保证幂等。 */
    public void markWaybillPaid(String waybillId) {
        this.logisticsRestClient.post()
                .uri(MARK_PAID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("waybillId", waybillId))
                .retrieve()
                .toBodilessEntity();
    }
}
