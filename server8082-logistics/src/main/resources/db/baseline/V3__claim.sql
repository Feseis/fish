-- V3__claim.sql
-- 理赔单：丢失/破损登记后，用户或管理端发起，管理端审核。

INSERT INTO exception_reason (exception_reason_id, reason_name, enabled) VALUES (10, '丢失', 1);
INSERT INTO trace_action (trace_action_id, action_name) VALUES (15, '登记丢件');

CREATE TABLE claim (
  claim_id             CHAR(36)      NOT NULL COMMENT '理赔单主键 UUID',
  claim_no             VARCHAR(20)   NOT NULL COMMENT '对外理赔单号：LP+yyMMdd+6位日序号',
  waybill_id           CHAR(36)      NOT NULL COMMENT '→ waybill.waybill_id',
  waybill_insurance_id CHAR(36)      NOT NULL COMMENT '→ waybill_insurance.waybill_insurance_id',
  auth_account_id      CHAR(36)      NULL     COMMENT 'App 申请人账号；管理端代录为空',
  applicant_name       VARCHAR(32)   NOT NULL COMMENT '申请人姓名快照',
  source               TINYINT       NOT NULL COMMENT '1 App 申请 2 管理端代录',
  claim_type           TINYINT       NOT NULL COMMENT '1丢失 2破损 3短少',
  loss_amount          DECIMAL(10,2) NOT NULL COMMENT '申报损失金额',
  claim_reason         VARCHAR(255)  NOT NULL COMMENT '理赔说明',
  evidence_paths       VARCHAR(1000) NULL     COMMENT '凭证图片相对路径，逗号分隔，最多 3 张',
  coverage_amount      DECIMAL(10,2) NOT NULL COMMENT '保额快照',
  approved_amount      DECIMAL(10,2) NULL     COMMENT '核定赔付金额',
  status               TINYINT       NOT NULL DEFAULT 0 COMMENT '0待审核 1待赔付 2已赔付 3已驳回 4已撤销',
  audit_operator_name  VARCHAR(32)   NULL     COMMENT '审核人',
  audited_at           DATETIME      NULL     COMMENT '审核时间',
  audit_remark         VARCHAR(255)  NULL     COMMENT '审核意见/驳回原因',
  payout_no            VARCHAR(32)   NULL     COMMENT '赔付单号',
  paid_at              DATETIME      NULL     COMMENT '赔付时间',
  created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (claim_id),
  UNIQUE KEY uk_claim_no (claim_no),
  KEY idx_waybill (waybill_id),
  KEY idx_account_time (auth_account_id, created_at),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='理赔单表';
