-- V15__waybill_inbound_trace.sql
-- 网点机器入站：轨迹记录发生网点，新增动作 14，运单状态补 10 已入站。

ALTER TABLE waybill_trace
  ADD COLUMN logistics_site_id CHAR(36) NULL
      COMMENT '事件发生网点 → logistics_site.logistics_site_id；旧轨迹为 NULL' AFTER status_after,
  ADD KEY idx_waybill_trace (waybill_id, waybill_trace_id);

ALTER TABLE waybill
  MODIFY COLUMN status TINYINT NOT NULL DEFAULT 1
      COMMENT '1待揽收 2已揽收 3运输中 4派送中 5已签收 6已取消 7异常 8退回中 9已退回 10已入站';

INSERT INTO trace_action (trace_action_id, action_name) VALUES (14, '进入网点/转运中心');
