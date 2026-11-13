-- V9__add_waybill_pay_status.sql
-- 运单支付状态快照。物流与支付分库，不能联立查询；
-- 寄付运单创建时为 0 待付款，支付成功后由 payment 主动回写 1；
-- 到付运单无需预付，直接置 2。

ALTER TABLE waybill
  ADD COLUMN pay_status TINYINT NOT NULL DEFAULT 0
  COMMENT '0未支付 1已支付 2无需支付（到付）' AFTER pay_method;

UPDATE waybill SET pay_status = 2 WHERE pay_method = 2;
