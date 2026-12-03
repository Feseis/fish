package me.feseis.fish.logistics.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 交接单行为配置。
 */
@ConfigurationProperties(prefix = "logistics.handover")
public record HandoverProperties(Boolean autoInboundOnArrive) {

    /** 默认开启；显式配置 false 才关闭。 */
    public boolean autoInboundOnArriveEnabled() {
        return autoInboundOnArrive == null || autoInboundOnArrive;
    }
}
