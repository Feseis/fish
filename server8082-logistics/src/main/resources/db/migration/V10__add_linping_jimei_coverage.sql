-- V10__add_linping_jimei_coverage.sql
-- 新增临平区、集美区网点覆盖与目的端路由规则。
-- 归属：330113 临平 → 杭州拱墅营业网点；350211 集美 → 厦门湖里营业网点。
-- 寄件端无需规则，营业网点会自动走「到上级转运中心」的支线。

INSERT INTO logistics_site_area (logistics_site_id, adcode) VALUES
  ('11111111-1111-1111-1111-111111111104', '330113'),
  ('11111111-1111-1111-1111-111111111106', '350211')
ON DUPLICATE KEY UPDATE logistics_site_id = VALUES(logistics_site_id);

INSERT INTO route_rule
  (route_rule_id, current_site_id, dest_adcode_prefix, transport_line_id, enabled)
VALUES
  ('44444444-4444-4444-4444-444444444407',
   '11111111-1111-1111-1111-111111111101', '330113',
   '33333333-3333-3333-3333-333333333304', 1),
  ('44444444-4444-4444-4444-444444444408',
   '11111111-1111-1111-1111-111111111102', '350211',
   '33333333-3333-3333-3333-333333333308', 1)
ON DUPLICATE KEY UPDATE
  transport_line_id = VALUES(transport_line_id),
  enabled = 1;
