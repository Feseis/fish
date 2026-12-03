-- V24__handover_void.sql
-- 交接单支持「已作废」：管理端可作废待发且未装车的交接单。

ALTER TABLE handover
  MODIFY COLUMN status TINYINT NOT NULL DEFAULT 0 COMMENT '0待发 1在途 2已到达 3已作废';
