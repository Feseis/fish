-- V23__workbench_audit_log.sql
-- 工作台管理端操作审计：登录与写操作留痕。

CREATE TABLE workbench_audit_log (
  workbench_audit_log_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '审计主键，自增',
  operator_phone VARCHAR(20)  NOT NULL COMMENT '操作人手机号；登录失败时为提交的手机号',
  operator_name  VARCHAR(32)  NULL     COMMENT '操作人姓名快照，登录成功后可取',
  action         VARCHAR(32)  NOT NULL COMMENT '动作：LOGIN/LOGIN_DENIED/LOGOUT/HANDOVER_CREATE',
  target_type    VARCHAR(32)  NULL     COMMENT '目标类型：SESSION/SITE/HANDOVER',
  target_id      VARCHAR(64)  NULL     COMMENT '目标标识，如网点编码或交接单号',
  detail         VARCHAR(500) NULL     COMMENT '补充说明',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (workbench_audit_log_id),
  KEY idx_operator_time (operator_phone, created_at),
  KEY idx_action_time (action, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='工作台操作审计表';
