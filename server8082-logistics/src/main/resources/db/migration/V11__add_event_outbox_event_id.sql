-- V11__add_event_outbox_event_id.sql
-- 为 event_outbox 增加稳定事件 ID，防止同一业务事件被重复写入。
-- 历史行回填为 legacy:{自增ID}，只保证唯一，不参与新业务去重。

ALTER TABLE event_outbox
  ADD COLUMN event_id VARCHAR(128) NULL
  COMMENT '稳定事件ID，格式：event_type:biz_type:biz_id:关联ID' AFTER event_outbox_id;

UPDATE event_outbox
SET event_id = CONCAT('legacy:', event_outbox_id)
WHERE event_id IS NULL;

ALTER TABLE event_outbox
  MODIFY COLUMN event_id VARCHAR(128) NOT NULL
  COMMENT '稳定事件ID，格式：event_type:biz_type:biz_id:关联ID';

ALTER TABLE event_outbox
  ADD UNIQUE KEY uk_event_id (event_id);
