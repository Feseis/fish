package me.feseis.fish.logistics.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 揽收行为配置。
 */
@ConfigurationProperties(prefix = "logistics.pickup")
public record PickupProperties(Boolean autoInboundOnPickup, Boolean batchAll) {

    /** 默认开启；显式配置 false 才关闭。 */
    public boolean autoInboundOnPickupEnabled() {
        return autoInboundOnPickup == null || autoInboundOnPickup;
    }

    /** 一键揽收隐藏入口；默认开启，生产可关闭。 */
    public boolean batchAllEnabled() {
        return batchAll == null || batchAll;
    }
}
