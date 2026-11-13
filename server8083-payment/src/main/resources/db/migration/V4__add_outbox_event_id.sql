-- V4__add_outbox_event_id.sql
-- 为 payment_outbox 增加稳定事件 ID，防止同一业务事件被重复写入。
-- 历史行回填为 legacy:{自增ID}，只保证唯一，不参与新业务去重。

ALTER TABLE payment_outbox
  ADD COLUMN event_id VARCHAR(128) NULL
  COMMENT '稳定事件ID，格式：event_type:biz_type:biz_id:关联ID' AFTER payment_outbox_id;

UPDATE payment_outbox
SET event_id = CONCAT('legacy:', payment_outbox_id)
WHERE event_id IS NULL;

ALTER TABLE payment_outbox
  MODIFY COLUMN event_id VARCHAR(128) NOT NULL
  COMMENT '稳定事件ID，格式：event_type:biz_type:biz_id:关联ID';

ALTER TABLE payment_outbox
  ADD UNIQUE KEY uk_event_id (event_id);
