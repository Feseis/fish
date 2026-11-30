-- V5__add_payment_pay_method.sql
-- 支付单记录付款方式，供超时关闭时区分寄付与到付。
ALTER TABLE payment
  ADD COLUMN pay_method TINYINT UNSIGNED NOT NULL DEFAULT 1
    COMMENT '1寄付 2到付' AFTER pay_channel;

-- 历史匿名单均为到付/退回运费，按到付回填；寄付单保持默认 1。
UPDATE payment SET pay_method = 2 WHERE payer_type = 2;
