-- V4__pricing_and_claim_guard.sql
-- 用生成列 + 唯一索引保证：
-- 1) 同一寄收关系最多一条启用运费规则；
-- 2) 同一运单最多一笔进行中/已赔付理赔（与 ClaimMapper.countBlockingByWaybillId 的 0/1/2 口径一致）。

ALTER TABLE price_rule
  ADD COLUMN enabled_relation_id TINYINT UNSIGNED
    GENERATED ALWAYS AS (IF(enabled = 1, freight_relation_id, NULL)) STORED
    COMMENT '启用中的寄收关系；禁用时为 NULL，不参与唯一',
  ADD UNIQUE KEY uk_price_rule_enabled_relation (enabled_relation_id);

ALTER TABLE claim
  ADD COLUMN blocking_waybill_id CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci
    GENERATED ALWAYS AS (CASE WHEN status IN (0, 1, 2) THEN waybill_id ELSE NULL END) STORED
    COMMENT '进行中/已赔付的运单；终态时为 NULL，不参与唯一',
  ADD UNIQUE KEY uk_claim_blocking_waybill (blocking_waybill_id);
