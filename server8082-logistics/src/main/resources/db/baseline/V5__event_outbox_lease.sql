-- V5__event_outbox_lease.sql
-- 多实例投递：用数据库租约认领事件，避免同一事件被多个实例重复投递。
-- locked_by 为单次投递的唯一标识（UUID），locked_until 到期后即可被其他实例重新认领。

ALTER TABLE event_outbox
  ADD COLUMN locked_by VARCHAR(64) COLLATE utf8mb4_general_ci DEFAULT NULL
    COMMENT '租约持有者，单次投递生成的 UUID；空表示未认领' AFTER last_error,
  ADD COLUMN locked_until DATETIME DEFAULT NULL
    COMMENT '租约到期时间；到期后允许其他实例重新认领' AFTER locked_by,
  ADD KEY idx_status_target_lock (status, target_service, locked_until);
