-- V17__add_resource_current_site.sql
-- 车辆与员工增加当前位置，车辆/司机随交接单到达更新；历史仍以 handover 为准。

ALTER TABLE vehicle
  ADD COLUMN current_site_id CHAR(36) NULL
      COMMENT '车辆当前所在网点 → logistics_site.logistics_site_id；到达时更新' AFTER logistics_site_id,
  ADD KEY idx_vehicle_current_site (current_site_id);

UPDATE vehicle
SET current_site_id = logistics_site_id
WHERE current_site_id IS NULL;

ALTER TABLE logistics_staff
  ADD COLUMN current_site_id CHAR(36) NULL
      COMMENT '员工当前所在网点；司机到达时随车更新' AFTER logistics_site_id,
  ADD KEY idx_staff_current_site (current_site_id);

UPDATE logistics_staff
SET current_site_id = logistics_site_id
WHERE current_site_id IS NULL;
