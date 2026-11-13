-- V13__reassign_demo_staff_to_business_sites.sql
-- 演示数据修正：转运中心不应有快递员，把现有员工挪到缺人的营业网点。
-- 只改归属网点，不新增员工、不改岗位；重复执行时影响行数为 0。

UPDATE logistics_staff
SET logistics_site_id = '11111111-1111-1111-1111-111111111104'
WHERE logistics_site_id = '11111111-1111-1111-1111-111111111101'
ORDER BY logistics_staff_id
LIMIT 1;

UPDATE logistics_staff
SET logistics_site_id = '11111111-1111-1111-1111-111111111106'
WHERE logistics_site_id = '11111111-1111-1111-1111-111111111102'
ORDER BY logistics_staff_id
LIMIT 1;
