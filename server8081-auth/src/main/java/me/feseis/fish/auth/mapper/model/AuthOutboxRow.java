package me.feseis.fish.auth.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 认证服务跨库事件行。event_type：1姓名变更、2手机号变更。
 */
@Data
public class AuthOutboxRow {
    private Long authOutboxId;
    private Integer targetService;
    private Integer eventType;
    private String authAccountId;
    private String oldValue;
    private String newValue;
    private Integer status;
    private Integer retryCount;
    private LocalDateTime nextRetryAt;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
