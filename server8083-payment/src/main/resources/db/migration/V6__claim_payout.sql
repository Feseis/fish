-- V6__claim_payout.sql
-- 理赔赔付单：独立于退款的资金出口，按理赔单号幂等。

CREATE TABLE payment_payout (
  payout_id        CHAR(36)      NOT NULL COMMENT '赔付单主键 UUID',
  payout_no        VARCHAR(32)   NOT NULL COMMENT '对外赔付单号 CP+yyMMdd+8位日序号',
  claim_id         CHAR(36)      NOT NULL COMMENT '→ logistics claim.claim_id',
  claim_no         VARCHAR(20)   NULL     COMMENT '理赔单号快照',
  waybill_id       CHAR(36)      NULL     COMMENT '关联运单',
  payment_id       CHAR(36)      NULL     COMMENT '原支付单，可空',
  amount           DECIMAL(10,2) NOT NULL COMMENT '赔付金额',
  pay_channel      TINYINT       NOT NULL DEFAULT 1 COMMENT '1模拟 2支付宝（预留）',
  status           TINYINT       NOT NULL DEFAULT 1 COMMENT '1待打款 2已打款 3失败',
  channel_trade_no VARCHAR(64)   NULL     COMMENT '渠道流水号',
  fail_reason      VARCHAR(255)  NULL     COMMENT '失败原因',
  paid_at          DATETIME      NULL     COMMENT '打款时间',
  created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (payout_id),
  UNIQUE KEY uk_claim (claim_id),
  UNIQUE KEY uk_payout_no (payout_no),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='理赔赔付单表';
