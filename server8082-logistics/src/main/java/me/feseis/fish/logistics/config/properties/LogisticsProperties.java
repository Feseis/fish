package me.feseis.fish.logistics.config.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 物流服务自有配置。高德走 Web 服务 Key，只存在服务端；auth 用于令牌校验；payment 用于寄付建单。
 */
@Validated
@ConfigurationProperties(prefix = "logistics")
public record LogisticsProperties(Amap amap, Auth auth, Payment payment, Sms sms, Upload upload,
                                  @NotBlank(message = "内部调用令牌不能为空") String internalToken) {

    public record Amap(String baseUrl, String key) {
    }

    public record Auth(String baseUrl) {
    }

    public record Payment(String baseUrl) {
    }

    public record Sms(String baseUrl) {
    }

    public record Upload(String pickupPhotoDir, String claimEvidenceDir) {
    }
}
