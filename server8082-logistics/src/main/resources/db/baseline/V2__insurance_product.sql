-- V2__insurance_product.sql
-- 保障从运费中拆出：套餐固定保费 + 固定保额，运单只保存保障单快照。

CREATE TABLE insurance_product (
  insurance_product_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '保障套餐主键',
  product_name         VARCHAR(32)     NOT NULL COMMENT '套餐名，如「基础保障」',
  coverage_amount      DECIMAL(10,2)   NOT NULL COMMENT '最高赔付保额 元',
  premium_amount       DECIMAL(10,2)   NOT NULL COMMENT '固定保费 元',
  enabled              TINYINT         NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  remark               VARCHAR(255)    NULL     COMMENT '说明',
  created_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (insurance_product_id),
  UNIQUE KEY uk_product_name (product_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='运输保障套餐表';

CREATE TABLE waybill_insurance (
  waybill_insurance_id CHAR(36)       NOT NULL COMMENT '保障单主键 UUID',
  waybill_id           CHAR(36)       NOT NULL COMMENT '→ waybill.waybill_id，一单一保',
  insurance_product_id BIGINT UNSIGNED NOT NULL COMMENT '→ insurance_product.insurance_product_id',
  product_name_snapshot VARCHAR(32)   NOT NULL COMMENT '套餐名快照',
  coverage_amount      DECIMAL(10,2)  NOT NULL COMMENT '保额快照',
  premium_amount       DECIMAL(10,2)  NOT NULL COMMENT '保费快照',
  status               TINYINT        NOT NULL DEFAULT 1 COMMENT '1保障中 2已退保 3已理赔',
  insured_at           DATETIME       NOT NULL COMMENT '投保时间',
  cancelled_at         DATETIME       NULL     COMMENT '退保时间',
  created_at           DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (waybill_insurance_id),
  UNIQUE KEY uk_waybill (waybill_id),
  KEY idx_product (insurance_product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='运单保障单表';

INSERT INTO insurance_product (product_name, coverage_amount, premium_amount, enabled, remark) VALUES
  ('基础保障',  1000.00,  3.00, 1, '适合小件；最高赔付 1000 元'),
  ('标准保障',  3000.00,  8.00, 1, '适合常规件；最高赔付 3000 元'),
  ('尊享保障',  8000.00, 20.00, 1, '适合贵重件；最高赔付 8000 元');

ALTER TABLE waybill
  DROP COLUMN declared_value,
  DROP COLUMN insured_fee,
  DROP COLUMN insurance_rule_id;

DROP TABLE insurance_rule;
