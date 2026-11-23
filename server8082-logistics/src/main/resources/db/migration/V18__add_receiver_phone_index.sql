-- V18__add_receiver_phone_index.sql
-- 收件人可见「我的快递」：按收件手机号查询运单，补普通非唯一索引。

ALTER TABLE waybill
  ADD KEY idx_receiver_phone (receiver_phone, created_at);
