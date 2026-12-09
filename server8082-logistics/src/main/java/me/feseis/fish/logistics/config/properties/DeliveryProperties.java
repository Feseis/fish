package me.feseis.fish.logistics.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 派送行为配置。
 */
@ConfigurationProperties(prefix = "logistics.delivery")
public record DeliveryProperties(Boolean batchAll) {

    /** 一键派送演示入口；默认开启，生产可配置 false 关闭。 */
    public boolean batchAllEnabled() {
        return batchAll == null || batchAll;
    }
}
