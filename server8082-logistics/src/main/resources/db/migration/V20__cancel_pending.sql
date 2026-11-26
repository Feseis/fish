-- 两阶段取消：待生效/已生效/已失效
ALTER TABLE waybill_cancel
  ADD COLUMN status TINYINT NOT NULL DEFAULT 2
      COMMENT '1待生效 2已生效 3已失效' AFTER status_before,
  ADD COLUMN invalid_reason VARCHAR(255) NULL
      COMMENT '已失效原因' AFTER cancelled_at,
  ADD KEY idx_waybill_status (waybill_id, status);

ALTER TABLE waybill_cancel
  MODIFY COLUMN status_before TINYINT NOT NULL
      COMMENT '取消前运单状态，允许 1待揽收/2已揽收/3运输中/7异常/10已入站',
  MODIFY COLUMN cancelled_at DATETIME NULL
      COMMENT '生效时间；待生效、驳回或撤回时保持 NULL';

ALTER TABLE waybill_return
  MODIFY COLUMN status_before TINYINT NOT NULL
      COMMENT '发起前运单状态，允许 3运输中/4派送中/7异常/10已入站；取消联动为 10';
