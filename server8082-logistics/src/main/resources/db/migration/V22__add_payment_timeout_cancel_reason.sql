-- V22__add_payment_timeout_cancel_reason.sql
-- 支付超时自动取消使用的系统取消原因。
INSERT INTO cancel_reason (cancel_reason_id, reason_name, enabled) VALUES
  (8, '支付超时未支付', 1);
