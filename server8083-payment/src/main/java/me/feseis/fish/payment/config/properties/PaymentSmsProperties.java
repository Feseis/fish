package me.feseis.fish.payment.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * payment 调 sms 的地址配置。默认本机 8084。
 */
@ConfigurationProperties(prefix = "payment.sms")
public record PaymentSmsProperties(String baseUrl) {

    public String baseUrl() {
        return baseUrl == null || baseUrl.isBlank() ? "http://localhost:8084" : baseUrl;
    }
}
