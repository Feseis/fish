-- V16__handover_manifest.sql
-- 交接单支持「建单即生成清单」：loaded_at 为空表示待装车，有值表示已装车。

ALTER TABLE handover_item
  MODIFY COLUMN loaded_at DATETIME NULL DEFAULT NULL
      COMMENT '装车时间；NULL=待装车，建单生成清单时预插入';
