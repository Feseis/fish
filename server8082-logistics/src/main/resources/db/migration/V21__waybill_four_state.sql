-- 运单四维状态：运输阶段 + 业务分支 + 异常标记 + 路由方向（D-106）
ALTER TABLE waybill
  ADD COLUMN biz_status TINYINT NOT NULL DEFAULT 0
      COMMENT '0正常 1已取消 2退回中 3已退回' AFTER status,
  ADD COLUMN exception_status TINYINT NOT NULL DEFAULT 0
      COMMENT '0正常 1异常' AFTER biz_status,
  ADD COLUMN route_direction TINYINT NOT NULL DEFAULT 1
      COMMENT '1正向 2退回' AFTER exception_status,
  ADD KEY idx_biz_site (biz_status, exception_status, status, current_site_id);

ALTER TABLE waybill
  MODIFY COLUMN status TINYINT NOT NULL DEFAULT 1
      COMMENT '1待揽收 2已揽收 3运输中 10已入站 4派送中 5已签收；取消/异常/退回见 biz_status、exception_status、route_direction';

ALTER TABLE waybill_trace
  ADD COLUMN biz_status_after TINYINT NULL
      COMMENT '事件后业务分支：0正常 1已取消 2退回中 3已退回；旧轨迹为 NULL' AFTER status_after;

-- 回填 6 已取消：在网点则回到 10，已揽收则 2，否则 1
UPDATE waybill
SET biz_status = 1,
    route_direction = 1,
    status = CASE
               WHEN current_site_id IS NOT NULL THEN 10
               WHEN picked_at IS NOT NULL THEN 2
               ELSE 1
             END
WHERE status = 6;

-- 回填 7 异常：status 取最近一条异常的 status_before
UPDATE waybill w
JOIN (
  SELECT e.waybill_id, e.status_before
  FROM waybill_exception e
  JOIN (
    SELECT waybill_id, MAX(created_at) AS max_created
    FROM waybill_exception
    GROUP BY waybill_id
  ) latest
    ON latest.waybill_id = e.waybill_id
   AND latest.max_created = e.created_at
) ex ON ex.waybill_id = w.waybill_id
SET w.status = CASE WHEN ex.status_before IN (1, 2, 3, 4, 5, 10) THEN ex.status_before ELSE 10 END,
    w.exception_status = 1
WHERE w.status = 7;

-- 回填 8 退回中：已装车的在途段回到 3，否则视为在网点 10
UPDATE waybill w
SET w.biz_status = 2,
    w.route_direction = 2,
    w.status = CASE
                 WHEN EXISTS (
                   SELECT 1
                   FROM handover_item hi
                   JOIN handover h ON h.handover_id = hi.handover_id
                   WHERE hi.waybill_id = w.waybill_id
                     AND hi.loaded_at IS NOT NULL
                     AND h.status IN (0, 1)
                 ) THEN 3
                 ELSE 10
               END
WHERE w.status = 8;

-- 回填 9 已退回
UPDATE waybill
SET status = 10,
    biz_status = 3,
    route_direction = 2
WHERE status = 9;

-- 回填旧轨迹业务分支；status_after 保留历史值
UPDATE waybill_trace
SET biz_status_after = CASE status_after
                         WHEN 6 THEN 1
                         WHEN 8 THEN 2
                         WHEN 9 THEN 3
                         ELSE 0
                       END
WHERE biz_status_after IS NULL
  AND status_after IN (6, 7, 8, 9);
