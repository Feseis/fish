-- V6__waybill_pay_status_refund_comment.sql
-- 运单支付状态补充「3 已退款」，与 WaybillService.markRefunded 的写入保持一致。
-- 注：V5 已被 event_outbox_lease 占用，本脚本顺延为 V6。

ALTER TABLE waybill
  MODIFY COLUMN pay_status TINYINT NOT NULL DEFAULT 0
      COMMENT '0未支付 1已支付 2无需支付（到付） 3已退款';
