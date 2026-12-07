package me.feseis.fish.logistics.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 交接单行为配置。
 */
@ConfigurationProperties(prefix = "logistics.handover")
public record HandoverProperties(Boolean autoInboundOnArrive, Boolean autoResetResourcesOnArrive) {

    /** 默认开启；显式配置 false 才关闭。 */
    public boolean autoInboundOnArriveEnabled() {
        return autoInboundOnArrive == null || autoInboundOnArrive;
    }

    /** 到达后是否把本单司机与车辆复位回归属网点；默认开启。 */
    public boolean autoResetResourcesOnArriveEnabled() {
        return autoResetResourcesOnArrive == null || autoResetResourcesOnArrive;
    }
}
