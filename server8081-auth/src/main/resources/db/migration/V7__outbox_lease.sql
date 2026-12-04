-- V7__outbox_lease.sql
-- 投递租约：HTTP 调用移出进程内锁后，用租约列保证多实例下同一事件只被一个实例处理。

ALTER TABLE auth_outbox
  ADD COLUMN locked_by    VARCHAR(64) NULL COMMENT '当前投递实例标识' AFTER last_error,
  ADD COLUMN locked_until DATETIME    NULL COMMENT '租约到期时间，到期后可被其他实例重新领取' AFTER locked_by;

ALTER TABLE auth_outbox
  ADD KEY idx_status_lock (status, locked_until);
