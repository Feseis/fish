-- V9__payment_hardening.sql
-- 支付收尾加固：活跃业务唯一、退款回查租约、催收提醒唯一。
--
-- 上线前自检（两条查询都应返回空；否则唯一键会因存量冲突导致迁移失败，先按注释人工清理）：
-- 1) 同一业务存在多条活跃支付单（status IN (1,2,6)）：
--    SELECT biz_type, biz_id, COUNT(*) FROM payment
--     WHERE status IN (1,2,6) GROUP BY biz_type, biz_id HAVING COUNT(*) > 1;
--    清理时不要删除已收款单：先核对每条的 status/amount/channel_trade_no，
--    保留最新一条，其余按实际资金状态处理（未收款置关闭/退款处理，已收款走退款）：
--    -- UPDATE payment SET status = 4, closed_at = NOW() WHERE payment_id = '<重复单ID>';
-- 2) 同一支付单同一提醒序号存在多条催收记录：
--    SELECT payment_id, remind_type, remind_no, COUNT(*) FROM payment_reminder
--     GROUP BY payment_id, remind_type, remind_no HAVING COUNT(*) > 1;
--    -- DELETE FROM payment_reminder WHERE payment_reminder_id = '<多余记录ID>';

-- 同一业务仅一条活跃支付单：待支付/已支付/超时待介入时占位，其余状态为 NULL。
ALTER TABLE payment
  ADD COLUMN active_biz_key VARCHAR(96)
    GENERATED ALWAYS AS (
      CASE WHEN status IN (1, 2, 6) THEN CONCAT(biz_type, ':', biz_id) ELSE NULL END
    ) STORED
    COMMENT '活跃业务唯一键：status IN (1,2,6) 时为 biz_type:biz_id，其余为 NULL；唯一索引保证同一业务仅一条活跃单'
    AFTER paid_biz_key;

ALTER TABLE payment
  ADD UNIQUE KEY uk_active_biz (active_biz_key);

-- 退款回查租约：多实例按行认领，到期后可被其他实例重新认领。
ALTER TABLE refund
  ADD COLUMN locked_by VARCHAR(64) NULL COMMENT '退款回查租约持有者：实例标识' AFTER refund_remark,
  ADD COLUMN locked_until DATETIME NULL COMMENT '租约到期时间，到期后可被其他实例重新认领' AFTER locked_by,
  ADD KEY idx_status_lease (status, locked_until);

-- 催收提醒唯一：同一支付单同一提醒序号只允许一条记录，作为多实例发送前的抢占依据。
ALTER TABLE payment_reminder
  MODIFY COLUMN result TINYINT UNSIGNED NOT NULL COMMENT '0发送中 1成功 2失败',
  DROP INDEX idx_payment_remind,
  ADD UNIQUE KEY uk_payment_remind (payment_id, remind_type, remind_no);
