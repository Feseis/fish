-- V12__add_waybill_exception_resolved_at.sql
-- 异常解除后记录处理时间，避免只能靠轨迹回溯。

ALTER TABLE waybill_exception
  ADD COLUMN resolved_at DATETIME NULL
  COMMENT '异常解除时间；未解除为 NULL' AFTER status_before;
