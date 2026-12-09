-- V25__claim_base_liability.sql
-- 无运输保障的丢失按基础承运责任赔付：理赔单允许不关联保障单。
-- coverage_amount 对保障单是保额快照，对基础责任是赔付上限快照。

ALTER TABLE claim
  MODIFY COLUMN waybill_insurance_id CHAR(36) NULL
    COMMENT '→ waybill_insurance.waybill_insurance_id；NULL 表示基础承运责任',
  MODIFY COLUMN coverage_amount DECIMAL(10,2) NOT NULL
    COMMENT '赔付上限快照：保额或基础承运责任上限';
