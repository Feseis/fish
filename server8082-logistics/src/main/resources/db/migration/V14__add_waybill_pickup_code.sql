-- V14__add_waybill_pickup_code.sql
-- 揽收凭证：支付成功后为运单生成 6 位发货码，揽收员凭「运单号 + 发货码」核验。
-- 未支付运单为 NULL；旧数据由一次性清理脚本删除，不做回填。

ALTER TABLE waybill
  ADD COLUMN pickup_code CHAR(6) NULL COMMENT '发货码，6 位数字；支付成功后生成，揽收核验用' AFTER pay_status,
  ADD UNIQUE KEY uk_pickup_code (pickup_code);
