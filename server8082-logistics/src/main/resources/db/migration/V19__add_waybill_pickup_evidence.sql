-- V19__add_waybill_pickup_evidence.sql
-- 揽收身份证照片取证：一单一记录，照片落盘，表内只存相对路径。

CREATE TABLE waybill_pickup_evidence (
  waybill_pickup_evidence_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '取证主键',
  waybill_id  CHAR(36)    COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  waybill_no  VARCHAR(20) NOT NULL COMMENT '运单号快照',
  photo_path  VARCHAR(255) NOT NULL COMMENT '照片相对路径，如 20261119/{uuid}.jpg',
  staff_id    CHAR(36)    COLLATE utf8mb4_general_ci NOT NULL COMMENT '揽收员 → logistics_staff.logistics_staff_id',
  staff_name  VARCHAR(32) NOT NULL COMMENT '揽收员姓名快照',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (waybill_pickup_evidence_id),
  UNIQUE KEY uk_waybill (waybill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT='揽收身份证照片取证';
