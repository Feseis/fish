-- 清空运单数据.sql
-- 一次性脚本：删除全部运单及其关联数据，为「核验揽收」新流程清场。
-- 不可逆，执行前请确认已停止 8082 / 8083 业务写入。
-- 保留：账号、员工、网点、线路、车辆、计价规则、字典、freight_relation。

USE fish_logistics;

DELETE FROM handover_item;
DELETE FROM waybill_trace;
DELETE FROM waybill_cancel;
DELETE FROM waybill_exception;
DELETE FROM waybill_return;
DELETE FROM handover;
DELETE FROM waybill;
DELETE FROM event_outbox WHERE biz_type IN (1, 2);

USE fish_payment;

DELETE FROM refund;
DELETE FROM payment_reminder;
DELETE FROM payment_outbox;
DELETE FROM payment;
