-- V8__payment_outbox_lease.sql
-- 投递租约：替代 MySQL 命名锁，支持多实例按行认领，HTTP 投递不占用数据库事务或锁。

ALTER TABLE payment_outbox
  ADD COLUMN locked_by VARCHAR(64) NULL COMMENT '租约持有者：投递实例标识' AFTER last_error;

ALTER TABLE payment_outbox
  ADD COLUMN locked_until DATETIME NULL COMMENT '租约到期时间，到期后可被其他实例重新认领' AFTER locked_by;

ALTER TABLE payment_outbox
  ADD KEY idx_status_lease (status, locked_until);
