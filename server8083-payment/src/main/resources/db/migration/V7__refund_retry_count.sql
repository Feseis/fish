-- V7__refund_retry_count.sql
-- 退款回查重试次数：每次失败 +1，达到 3 次置 status=3 失败终态，定时任务不再拾取。

ALTER TABLE refund
  ADD COLUMN retry_count INT NOT NULL DEFAULT 0 COMMENT '退款重试次数，达到 3 次置失败终态' AFTER status;
