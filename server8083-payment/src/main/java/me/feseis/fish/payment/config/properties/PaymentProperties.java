package me.feseis.fish.payment.config.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * payment 顶层运行参数。internal-token 是服务间调用的统一共享令牌。
 */
@Validated
@ConfigurationProperties(prefix = "payment")
public record PaymentProperties(@NotBlank String internalToken) {
}
