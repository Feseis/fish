package me.feseis.fish.logistics.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * DeepSeek 配置。密钥只从服务端环境变量注入，绝不下发客户端。
 */
@ConfigurationProperties(prefix = "logistics.ai.deepseek")
public record DeepSeekProperties(String baseUrl, String apiKey, String model, Integer timeoutSeconds) {

    private static final String DEFAULT_BASE_URL = "https://api.deepseek.com";
    private static final String DEFAULT_MODEL = "deepseek-chat";
    private static final int DEFAULT_TIMEOUT_SECONDS = 20;

    public String resolvedBaseUrl() {
        return baseUrl == null || baseUrl.isBlank() ? DEFAULT_BASE_URL : baseUrl.trim();
    }

    public String resolvedModel() {
        return model == null || model.isBlank() ? DEFAULT_MODEL : model.trim();
    }

    public int resolvedTimeoutMillis() {
        int seconds = timeoutSeconds == null
                ? DEFAULT_TIMEOUT_SECONDS
                : Math.max(5, Math.min(120, timeoutSeconds));
        return seconds * 1000;
    }

    public boolean configured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
