package me.feseis.fish.auth.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 物流服务内部调用。当前只有姓名变更同步，失败由 Outbox 重试。
 */
@Component
public class LogisticsClient {

    private final RestClient logisticsRestClient;

    public LogisticsClient(@Qualifier("logisticsRestClient") RestClient logisticsRestClient) {
        this.logisticsRestClient = logisticsRestClient;
    }

    public void notifyNameChanged(String accountId, String newName) {
        this.logisticsRestClient.post()
                .uri("/logistics/internal/staff/name-changed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new StaffNameChangedReq(accountId, newName))
                .retrieve()
                .toBodilessEntity();
    }

    private record StaffNameChangedReq(String accountId, String newName) {
    }
}
