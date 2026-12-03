package me.feseis.fish.payment.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * payment 调 logistics 的地址配置。默认本机 8082，便于本地联调。
 */
@ConfigurationProperties(prefix = "payment.logistics")
public record PaymentLogisticsProperties(String baseUrl, String internalToken) {

    public String baseUrl() {
        return baseUrl == null || baseUrl.isBlank() ? "http://localhost:8082" : baseUrl;
    }

    public String internalToken() {
        return internalToken == null || internalToken.isBlank() ? "fish-internal-dev" : internalToken;
    }
}
