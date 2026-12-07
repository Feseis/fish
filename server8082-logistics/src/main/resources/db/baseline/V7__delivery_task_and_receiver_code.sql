-- V7 派送任务与收件码
-- delivery_task：网点按区县给快递员拆派送任务；delivery_task_item 为任务清单。
-- waybill 增加收件码与失败/锁定计数，服务端签收核验用。

CREATE TABLE `delivery_task` (
  `delivery_task_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '派送任务主键，UUID',
  `delivery_task_no` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '对外任务号：DT+yyMMdd+6位日序号',
  `site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属网点 → logistics_site.logistics_site_id',
  `courier_staff_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '派送快递员 → logistics_staff.logistics_staff_id',
  `courier_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '快递员姓名快照',
  `courier_phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '快递员手机号快照',
  `area_summary` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '区县汇总，多区县以 / 分隔',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待派送 1派送中 2已完成 3已作废',
  `started_at` datetime DEFAULT NULL COMMENT '开始派送时间；待派送为 NULL',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间；未完成/作废为 NULL',
  `created_by_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人名称快照',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_task_id`),
  UNIQUE KEY `uk_delivery_task_no` (`delivery_task_no`),
  KEY `idx_site_status_time` (`site_id`,`status`,`created_at`),
  KEY `idx_courier_status` (`courier_staff_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='派送任务表';

CREATE TABLE `delivery_task_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '清单行主键，自增',
  `delivery_task_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ delivery_task.delivery_task_id',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `sort_no` int NOT NULL DEFAULT '0' COMMENT '清单内序号，按区县+收件地址排序',
  `active` tinyint DEFAULT NULL COMMENT '1占用；NULL已释放；唯一键 (waybill_id, active) 防一票多任务',
  `result` tinyint DEFAULT NULL COMMENT 'NULL未处理 1已签收 2投递失败',
  `finished_at` datetime DEFAULT NULL COMMENT '该票处理时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_waybill_active` (`waybill_id`,`active`),
  KEY `idx_task_sort` (`delivery_task_id`,`sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='派送任务清单表';

ALTER TABLE `waybill`
  ADD COLUMN `receiver_code` char(6) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '收件码，6 位数字；寄付支付成功后生成，签收核验用，重派不换' AFTER `pickup_code`,
  ADD COLUMN `receiver_code_fail_count` int NOT NULL DEFAULT '0' COMMENT '收件码连续错误次数，成功签收后清零' AFTER `receiver_code`,
  ADD COLUMN `receiver_code_locked_until` datetime DEFAULT NULL COMMENT '收件码锁定截止时间；连续错误 5 次锁 30 分钟' AFTER `receiver_code_fail_count`,
  ADD UNIQUE KEY `uk_receiver_code` (`receiver_code`);
