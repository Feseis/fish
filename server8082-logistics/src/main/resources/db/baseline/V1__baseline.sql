-- V1 baseline: current logistics schema (V1-V24) + seed rows.
-- Generated from fish_logistics at 2026-12-03. Do not edit manually.

-- MySQL dump 10.13  Distrib 8.4.8, for Win64 (x86_64)
--
-- Host: localhost    Database: fish_logistics
-- ------------------------------------------------------
-- Server version	8.4.8

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `approval`
--

DROP TABLE IF EXISTS `approval`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `approval` (
  `approval_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '审核记录主键，UUID',
  `biz_type` tinyint unsigned NOT NULL COMMENT '业务类型（全库统一词表）：2运单取消单 3员工入职申请单',
  `biz_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务记录主键：biz_type=2 时为 waybill_cancel.waybill_cancel_id；biz_type=3 时为 staff_apply.staff_apply_id',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '1待审核 2通过 3驳回 4已撤回',
  `apply_operator_type` tinyint unsigned NOT NULL COMMENT '申请人类型：1系统 2物流人员 3网点 4用户',
  `apply_operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '申请人ID；系统事件为 NULL',
  `apply_operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '申请人名称快照',
  `apply_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '申请说明',
  `audit_operator_type` tinyint unsigned DEFAULT NULL COMMENT '审核人类型，同申请人词表',
  `audit_operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '审核人ID',
  `audit_operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '审核人名称快照；系统审核时为 NULL',
  `audit_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '审核意见，驳回时填原因',
  `audited_at` datetime DEFAULT NULL COMMENT '审核完成时间；待审核为 NULL',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请即入库',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`approval_id`),
  UNIQUE KEY `uk_biz` (`biz_type`,`biz_id`),
  KEY `idx_status_time` (`status`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='通用审核记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `biz_seq`
--

DROP TABLE IF EXISTS `biz_seq`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_seq` (
  `biz` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '单号类型：WAYBILL运单 HANDOVER交接单',
  `seq_date` date NOT NULL COMMENT '日期，按 Asia/Shanghai',
  `current_seq` int unsigned NOT NULL COMMENT '当日已用序号',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`biz`,`seq_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='对外单号日序号表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cancel_reason`
--

DROP TABLE IF EXISTS `cancel_reason`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cancel_reason` (
  `cancel_reason_id` tinyint unsigned NOT NULL COMMENT '原因码，固定枚举，非自增',
  `reason_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '原因名，如「信息填写错误」',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；取消页只展示启用项',
  PRIMARY KEY (`cancel_reason_id`),
  UNIQUE KEY `uk_reason_name` (`reason_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='取消原因字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_outbox`
--

DROP TABLE IF EXISTS `event_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event_outbox` (
  `event_outbox_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '事件主键，自增',
  `event_id` varchar(128) COLLATE utf8mb4_general_ci NOT NULL COMMENT '稳定事件ID，格式：event_type:biz_type:biz_id:关联ID',
  `target_service` tinyint unsigned NOT NULL COMMENT '目标服务：1认证 3支付；服务码全库统一',
  `event_type` tinyint unsigned NOT NULL COMMENT '本表独立事件词表：1授予角色 2撤销角色 3业务终止（关单+退款）；不与 payment_outbox 共用',
  `auth_account_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '目标账号 → auth_account.auth_account_id；仅 auth 事件填写',
  `auth_role_id` tinyint unsigned DEFAULT NULL COMMENT '目标角色码，对应 auth_role.auth_role_id；仅 auth 事件填写',
  `biz_type` tinyint unsigned NOT NULL COMMENT '来源业务（全库统一词表）：1运单 2运单取消单 3员工入职申请单 4员工离职',
  `biz_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源业务主键：biz_type=1 为 waybill_id，2 为 waybill_cancel_id，3 为 staff_apply_id，4 为 logistics_staff_id',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '关联运单 → waybill.waybill_id；业务终止事件（event_type=3）必填，供支付服务按 waybill_id 定位运单支付单',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '1待投递 2已投递 3待重试 4已放弃',
  `retry_count` tinyint unsigned NOT NULL DEFAULT '0' COMMENT '已重试次数',
  `next_retry_at` datetime DEFAULT NULL COMMENT '下次重试时间；待投递为 NULL',
  `last_error` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最近一次失败原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`event_outbox_id`),
  UNIQUE KEY `uk_event_id` (`event_id`),
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_biz` (`biz_type`,`biz_id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='跨库事件投递表（Outbox）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exception_reason`
--

DROP TABLE IF EXISTS `exception_reason`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exception_reason` (
  `exception_reason_id` tinyint unsigned NOT NULL COMMENT '异常原因码，固定枚举，非自增',
  `reason_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '原因名，如「违禁品」「超区」「空头物流」',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；后台只展示启用项',
  PRIMARY KEY (`exception_reason_id`),
  UNIQUE KEY `uk_reason_name` (`reason_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='异常原因字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `freight_relation`
--

DROP TABLE IF EXISTS `freight_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `freight_relation` (
  `freight_relation_id` tinyint unsigned NOT NULL COMMENT '关系码，固定枚举，非自增',
  `relation_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '关系名，如「同城」「省内」「跨省」',
  PRIMARY KEY (`freight_relation_id`),
  UNIQUE KEY `uk_relation_name` (`relation_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='寄收关系字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `geo_address`
--

DROP TABLE IF EXISTS `geo_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `geo_address` (
  `geo_address_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '地理缓存主键 UUID',
  `poi_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '高德 POI ID，缓存键',
  `poi_name` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'POI 名称，如「XX小区」',
  `adcode` char(6) COLLATE utf8mb4_general_ci NOT NULL COMMENT '高德行政区划码；反查失败时拒绝入库',
  `province` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '省',
  `city` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '市；直辖市/省直辖县高德返回空，入库时以 province 填充',
  `district` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '区/县',
  `lng` decimal(10,6) NOT NULL COMMENT 'GCJ-02 经度，取自 POI 坐标',
  `lat` decimal(10,6) NOT NULL COMMENT 'GCJ-02 纬度，取自 POI 坐标',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`geo_address_id`),
  UNIQUE KEY `uk_poi` (`poi_id`),
  KEY `idx_adcode` (`adcode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='地址地理缓存';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `handover`
--

DROP TABLE IF EXISTS `handover`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `handover` (
  `handover_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '交接单主键 UUID',
  `handover_no` varchar(24) COLLATE utf8mb4_general_ci NOT NULL COMMENT '交接单号：HO+yyMMdd+6位日序号',
  `transport_line_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ transport_line.transport_line_id',
  `direction` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '运输方向：1正向 2退回',
  `from_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '交出网点快照 → logistics_site.logistics_site_id',
  `to_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '接收网点快照 → logistics_site.logistics_site_id',
  `vehicle_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '→ vehicle.vehicle_id；无车运输为空',
  `vehicle_plate` varchar(16) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '车牌快照，发车时写入，之后不随车辆换牌更新',
  `driver_staff_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '司机 → logistics_staff.logistics_staff_id；渠道未开放时为空',
  `driver_name` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '司机姓名快照',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '交接人姓名快照；与司机可能不是同一人',
  `departed_at` datetime DEFAULT NULL COMMENT '发车时间；待发为 NULL',
  `arrived_at` datetime DEFAULT NULL COMMENT '到达时间；在途为 NULL',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待发 1在途 2已到达 3已作废',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`handover_id`),
  UNIQUE KEY `uk_handover_no` (`handover_no`),
  KEY `idx_line_time` (`transport_line_id`,`departed_at`),
  KEY `idx_status` (`status`),
  KEY `idx_from_time` (`from_site_id`,`departed_at`),
  KEY `idx_to_time` (`to_site_id`,`departed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='交接单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `handover_item`
--

DROP TABLE IF EXISTS `handover_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `handover_item` (
  `handover_item_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '明细主键 UUID',
  `handover_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ handover.handover_id',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `loaded_at` datetime DEFAULT NULL COMMENT '装车时间；NULL=待装车，建单生成清单时预插入',
  PRIMARY KEY (`handover_item_id`),
  UNIQUE KEY `uk_handover_waybill` (`handover_id`,`waybill_id`),
  KEY `idx_waybill_time` (`waybill_id`,`loaded_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='交接单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `insurance_rule`
--

DROP TABLE IF EXISTS `insurance_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `insurance_rule` (
  `insurance_rule_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '规则主键，自增；改价新建一条',
  `rate` decimal(6,4) NOT NULL COMMENT '保价费率，如 0.0050 表示 0.5%',
  `min_fee` decimal(10,2) NOT NULL COMMENT '最低保价费 元',
  `max_declared_value` decimal(10,2) DEFAULT NULL COMMENT '最高申报价值 元；NULL 表示不限',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；全局只允许一条启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`insurance_rule_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='保价规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `item_category`
--

DROP TABLE IF EXISTS `item_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `item_category` (
  `item_category_id` tinyint unsigned NOT NULL COMMENT '类别码，固定枚举，非自增',
  `category_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '类别中文名，如文件/食品/数码',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；App 下拉只取启用项',
  PRIMARY KEY (`item_category_id`),
  UNIQUE KEY `uk_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='物品类别字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `logistics_site`
--

DROP TABLE IF EXISTS `logistics_site`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_site` (
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '网点主键，UUID；轨迹 operator_type=3 时作为 operator_id',
  `site_code` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '对外网点编码，如 HZ-XH-01；唯一且不回收，停用后仍占用',
  `site_name` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '网点名称；轨迹 operator_name 的取值来源',
  `site_type` tinyint unsigned NOT NULL COMMENT '1营业网点(揽收+派送) 2转运中心 3驿站/自提点',
  `parent_logistics_site_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '上级网点 → logistics_site.logistics_site_id；转运中心为 NULL，营业网点指向转运中心，驿站指向营业网点',
  `geo_address_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ geo_address.geo_address_id；省市区/adcode/坐标由缓存提供',
  `detail_addr` varchar(200) COLLATE utf8mb4_general_ci NOT NULL COMMENT '营业场所门牌，网点唯一可送达依据',
  `contact_phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '对外联系电话',
  `leader_name` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '当前负责人姓名；与 logistics_staff_id 在变更负责人时同一次写入',
  `logistics_staff_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '负责人 → logistics_staff.logistics_staff_id；待数据回填',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；不删行，历史轨迹仍需渲染',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`logistics_site_id`),
  UNIQUE KEY `uk_site_code` (`site_code`),
  KEY `idx_type` (`site_type`),
  KEY `idx_parent` (`parent_logistics_site_id`),
  KEY `idx_geo` (`geo_address_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='物流网点表（营业网点/转运中心/驿站）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `logistics_site_area`
--

DROP TABLE IF EXISTS `logistics_site_area`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_site_area` (
  `logistics_site_area_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '分区主键，自增；纯关联表，无可单独引用的业务身份',
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ logistics_site.logistics_site_id，必须是 site_type=1 的营业网点',
  `adcode` char(6) COLLATE utf8mb4_general_ci NOT NULL COMMENT '揽派责任区县码；一个区县只归属一个营业网点',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`logistics_site_area_id`),
  UNIQUE KEY `uk_adcode` (`adcode`),
  KEY `idx_site` (`logistics_site_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='营业网点揽派责任区表（区县 → 营业网点，1:N）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `logistics_site_merge`
--

DROP TABLE IF EXISTS `logistics_site_merge`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_site_merge` (
  `logistics_site_merge_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '撤并记录主键 UUID',
  `from_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '被撤并网点 → logistics_site.logistics_site_id',
  `to_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '并入网点 → logistics_site.logistics_site_id',
  `merged_at` datetime NOT NULL COMMENT '撤并生效时间',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作人姓名快照',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`logistics_site_merge_id`),
  KEY `idx_from_time` (`from_site_id`,`merged_at`),
  KEY `idx_to` (`to_site_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='网点撤并记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `logistics_staff`
--

DROP TABLE IF EXISTS `logistics_staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_staff` (
  `logistics_staff_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '人员主键 UUID；轨迹 operator_type=2 时作为 operator_id',
  `auth_account_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ auth_account.auth_account_id；跨库只存值',
  `staff_no` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '工号：岗位前缀-8位全局流水，如 KD-00000001；唯一且不回收，转岗不改',
  `staff_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名快照，入职时取自 auth_user_profile.real_name；由 auth_outbox 姓名变更事件同步',
  `staff_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号快照，入职时取自 auth_account.phone；由 auth_outbox 手机号变更事件同步',
  `staff_role` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '1快递员(揽收+派送) 2客服 3司机；当前实际只出现 1',
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '归属网点 → logistics_site.logistics_site_id',
  `current_site_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '员工当前所在网点；司机到达时随车更新',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1在职 0离职；不删行，历史轨迹仍需渲染',
  `hired_at` datetime NOT NULL COMMENT '当前雇佣段开始时间；重新入职时复位，历史见离职日志表',
  `left_at` datetime DEFAULT NULL COMMENT '离职时间；在职为 NULL，重新入职时清空',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`logistics_staff_id`),
  UNIQUE KEY `uk_auth_account` (`auth_account_id`),
  UNIQUE KEY `uk_staff_no` (`staff_no`),
  KEY `idx_site_role` (`logistics_site_id`,`staff_role`),
  KEY `idx_staff_current_site` (`current_site_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='物流人员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `price_rule`
--

DROP TABLE IF EXISTS `price_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `price_rule` (
  `price_rule_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '规则主键，自增；改价新建一条，不 UPDATE 历史行',
  `freight_relation_id` tinyint unsigned NOT NULL COMMENT '→ freight_relation.freight_relation_id',
  `first_weight` decimal(10,3) NOT NULL COMMENT '首重重量 kg，如 1.000',
  `first_price` decimal(10,2) NOT NULL COMMENT '首重价格 元',
  `extra_unit` decimal(10,3) NOT NULL COMMENT '续重单位 kg，如 0.500',
  `extra_price` decimal(10,2) NOT NULL COMMENT '每续重单位价格 元',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；同一关系只允许一条启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`price_rule_id`),
  KEY `idx_relation_enabled` (`freight_relation_id`,`enabled`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运费规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_reason`
--

DROP TABLE IF EXISTS `return_reason`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_reason` (
  `return_reason_id` tinyint unsigned NOT NULL COMMENT '退回原因码，固定枚举，非自增',
  `reason_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '原因名，如「收件人拒收」「地址不详」',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；后台只展示启用项',
  PRIMARY KEY (`return_reason_id`),
  UNIQUE KEY `uk_reason_name` (`reason_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='退回原因字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `route_rule`
--

DROP TABLE IF EXISTS `route_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `route_rule` (
  `route_rule_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '规则主键 UUID',
  `current_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '当前网点 → logistics_site.logistics_site_id；只允许 site_type=1/2',
  `dest_adcode_prefix` varchar(6) COLLATE utf8mb4_general_ci NOT NULL COMMENT '目的地区划前缀，如 33（省）、3301（市）、330106（区县）',
  `transport_line_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '下一跳线路 → transport_line.transport_line_id',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`route_rule_id`),
  UNIQUE KEY `uk_site_prefix` (`current_site_id`,`dest_adcode_prefix`),
  KEY `idx_line` (`transport_line_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='路由规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `staff_apply`
--

DROP TABLE IF EXISTS `staff_apply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_apply` (
  `staff_apply_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请单主键 UUID',
  `auth_account_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人账号 → auth_account.auth_account_id',
  `staff_training_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ staff_training.staff_training_id；归属网点由培训记录决定',
  `apply_staff_role` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '申请岗位：当前只允许 1快递员(揽收+派送)；客服/司机预留',
  `apply_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '申请人自述',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`staff_apply_id`),
  KEY `idx_account_time` (`auth_account_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='员工入职申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `staff_seq`
--

DROP TABLE IF EXISTS `staff_seq`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_seq` (
  `seq_name` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '序列名，当前只有 STAFF',
  `current_seq` int unsigned NOT NULL DEFAULT '0' COMMENT '已发序号',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`seq_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='员工工号全局序列';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `staff_training`
--

DROP TABLE IF EXISTS `staff_training`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_training` (
  `staff_training_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '培训记录主键 UUID',
  `staff_role` tinyint unsigned NOT NULL COMMENT '凭证对应岗位：1快递员 2客服 3司机；入职申请的 apply_staff_role 必须与之一致',
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '组织培训的网点 → logistics_site.logistics_site_id；也是入职后的归属网点',
  `trainee_auth_account_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '学员账号 → auth_account.auth_account_id；凭证核验依据',
  `trainee_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名快照，发证时取自 auth_user_profile.real_name；由 auth_outbox 姓名变更事件同步',
  `trainee_phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号快照，发证时取自 auth_account.phone',
  `trained_at` datetime NOT NULL COMMENT '培训完成时间',
  `result` tinyint unsigned NOT NULL COMMENT '1合格 2不合格',
  `voucher_code` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '培训凭证码，全局唯一；仅合格时生成，建议 12 位随机字母数字',
  `voucher_expire_at` datetime DEFAULT NULL COMMENT '凭证有效期',
  `issued_by_staff_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '录入/发证人 → logistics_staff.logistics_staff_id',
  `issued_by_staff_name` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发证人姓名快照，录入时写入，之后不随改名更新',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`staff_training_id`),
  UNIQUE KEY `uk_account_role` (`trainee_auth_account_id`,`staff_role`),
  UNIQUE KEY `uk_voucher` (`voucher_code`),
  KEY `idx_site_time` (`logistics_site_id`,`trained_at`),
  KEY `idx_account` (`trainee_auth_account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='网点培训与凭证表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `trace_action`
--

DROP TABLE IF EXISTS `trace_action`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trace_action` (
  `trace_action_id` tinyint unsigned NOT NULL COMMENT '动作码，固定枚举，非自增',
  `action_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '动作名，如揽收/到达/派送/本人签收',
  PRIMARY KEY (`trace_action_id`),
  UNIQUE KEY `uk_action_name` (`action_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='轨迹动作字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `transport_line`
--

DROP TABLE IF EXISTS `transport_line`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transport_line` (
  `transport_line_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '线路主键 UUID',
  `line_code` varchar(24) COLLATE utf8mb4_general_ci NOT NULL COMMENT '线路编码，如 ZX-HZ-SH-01；唯一且不回收',
  `origin_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '起点网点 → logistics_site.logistics_site_id',
  `dest_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '终点网点 → logistics_site.logistics_site_id',
  `line_type` tinyint unsigned NOT NULL COMMENT '1支线(营业网点↔转运中心) 2干线(转运中心↔转运中心)',
  `transit_hours` smallint unsigned NOT NULL COMMENT '标准时效，小时',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1启用 0停用；不删行，历史交接单仍需渲染',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`transport_line_id`),
  UNIQUE KEY `uk_line_code` (`line_code`),
  UNIQUE KEY `uk_origin_dest` (`origin_site_id`,`dest_site_id`,`line_type`),
  KEY `idx_origin` (`origin_site_id`,`enabled`),
  KEY `idx_dest` (`dest_site_id`,`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运输线路表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_address`
--

DROP TABLE IF EXISTS `user_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_address` (
  `user_address_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户地址条目 UUID',
  `auth_account_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ auth_account.auth_account_id；跨库只存值，不建外键',
  `geo_address_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ geo_address.geo_address_id',
  `contact_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系人手机号',
  `detail_addr` varchar(200) COLLATE utf8mb4_general_ci NOT NULL COMMENT '栋/单元/楼层/门牌',
  `tag` varchar(16) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '家/公司/学校，仅展示',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL COMMENT '软删除；复活时置空',
  PRIMARY KEY (`user_address_id`),
  UNIQUE KEY `uk_account_recipient` (`auth_account_id`,`geo_address_id`,`detail_addr`,`contact_name`,`contact_phone`),
  KEY `idx_geo` (`geo_address_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户地址簿';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vehicle`
--

DROP TABLE IF EXISTS `vehicle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vehicle` (
  `vehicle_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '车辆主键 UUID',
  `plate_no` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '车牌号，唯一；含新能源 8 位牌',
  `vehicle_type` tinyint unsigned NOT NULL COMMENT '1面包车 2厢式货车 3卡车',
  `load_weight` decimal(10,3) NOT NULL COMMENT '核定载重 kg',
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '归属网点 → logistics_site.logistics_site_id；支线车归营业网点，干线车归转运中心',
  `current_site_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '车辆当前所在网点 → logistics_site.logistics_site_id；到达时更新',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '1可用 2维修 3停用；停用不删行',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`vehicle_id`),
  UNIQUE KEY `uk_plate_no` (`plate_no`),
  KEY `idx_site_status` (`logistics_site_id`,`status`),
  KEY `idx_vehicle_current_site` (`current_site_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='公司车辆表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill`
--

DROP TABLE IF EXISTS `waybill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill` (
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '运单主键，UUID',
  `waybill_no` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '对外单号：FF+yyMMdd+6位日序号，如 FF251105000042',
  `auth_account_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '下单账号 → auth_account.auth_account_id；跨库只存值，不建外键',
  `sender_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '寄件人姓名',
  `sender_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '寄件人手机号',
  `sender_province` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '省',
  `sender_city` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '市；直辖市以省填充',
  `sender_district` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '区/县',
  `sender_detail_addr` varchar(200) COLLATE utf8mb4_general_ci NOT NULL COMMENT '详细门牌，唯一可送达依据',
  `sender_adcode` char(6) COLLATE utf8mb4_general_ci NOT NULL COMMENT '行政区划码；由 geo_address 带入，下单时必须非空',
  `sender_poi_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '高德 POI ID；D-022 规定 POI 必选，故非空',
  `sender_poi_name` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'POI 名称，辅助',
  `sender_lng` decimal(10,6) NOT NULL COMMENT 'GCJ-02 经度；POI 必选故非空',
  `sender_lat` decimal(10,6) NOT NULL COMMENT 'GCJ-02 纬度；POI 必选故非空',
  `receiver_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '收件人姓名',
  `receiver_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '收件人手机号',
  `receiver_province` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '省',
  `receiver_city` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '市；直辖市以省填充',
  `receiver_district` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '区/县',
  `receiver_detail_addr` varchar(200) COLLATE utf8mb4_general_ci NOT NULL COMMENT '详细门牌，唯一可送达依据',
  `receiver_adcode` char(6) COLLATE utf8mb4_general_ci NOT NULL COMMENT '行政区划码；由 geo_address 带入，下单时必须非空',
  `receiver_poi_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '高德 POI ID；D-022 规定 POI 必选，故非空',
  `receiver_poi_name` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'POI 名称，辅助',
  `receiver_lng` decimal(10,6) NOT NULL COMMENT 'GCJ-02 经度；POI 必选故非空',
  `receiver_lat` decimal(10,6) NOT NULL COMMENT 'GCJ-02 纬度；POI 必选故非空',
  `item_name` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '物品名称，用户填写',
  `item_category_id` tinyint unsigned DEFAULT NULL COMMENT '→ item_category.item_category_id；NULL 表示未分类',
  `item_weight` decimal(10,3) NOT NULL COMMENT '下单时用户填写的计费重量 kg；不做体积重',
  `declared_value` decimal(10,2) DEFAULT NULL COMMENT '申报价值，用户可选填；NULL 表示未申报，不参与保价',
  `freight_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '运费',
  `insured_fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '保价费，未申报时为 0',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '应付总额 = 运费 + 保价费',
  `price_rule_id` bigint unsigned DEFAULT NULL COMMENT '下单时使用的运费规则 → price_rule.price_rule_id；便于追溯费率',
  `insurance_rule_id` bigint unsigned DEFAULT NULL COMMENT '下单时使用的保价规则 → insurance_rule.insurance_rule_id；未申报保价时为 NULL',
  `pay_method` tinyint unsigned NOT NULL COMMENT '1寄付 2到付；下单必选，决定支付单建单时机',
  `pay_status` tinyint NOT NULL DEFAULT '0' COMMENT '0未支付 1已支付 2无需支付（到付）',
  `pickup_code` char(6) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发货码，6 位数字；支付成功后生成，揽收核验用',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '1待揽收 2已揽收 3运输中 10已入站 4派送中 5已签收；取消/异常/退回见 biz_status、exception_status、route_direction',
  `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '0正常 1已取消 2退回中 3已退回',
  `exception_status` tinyint NOT NULL DEFAULT '0' COMMENT '0正常 1异常',
  `route_direction` tinyint NOT NULL DEFAULT '1' COMMENT '1正向 2退回',
  `picked_at` datetime DEFAULT NULL COMMENT '揽收时间',
  `delivered_at` datetime DEFAULT NULL COMMENT '正常签收时间（状态5）；退回签收不写此字段，退回时间见 waybill_return.completed_at',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户备注',
  `current_site_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '当前所在网点 → logistics_site.logistics_site_id；揽收时写寄件网点，到达时更新',
  `sign_type` tinyint unsigned DEFAULT NULL COMMENT '1本人签收 2他人代收 3驿站签收；未签收为 NULL',
  `sign_name` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签收人姓名；本人签收可空，他人代收必填',
  `sign_phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签收人手机号；本人签收可空，他人代收必填',
  PRIMARY KEY (`waybill_id`),
  UNIQUE KEY `uk_waybill_no` (`waybill_no`),
  UNIQUE KEY `uk_pickup_code` (`pickup_code`),
  KEY `idx_account_time` (`auth_account_id`,`created_at`),
  KEY `idx_status_time` (`status`,`created_at`),
  KEY `idx_current_site` (`current_site_id`),
  KEY `idx_receiver_phone` (`receiver_phone`,`created_at`),
  KEY `idx_biz_site` (`biz_status`,`exception_status`,`status`,`current_site_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运单主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill_cancel`
--

DROP TABLE IF EXISTS `waybill_cancel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill_cancel` (
  `waybill_cancel_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '取消记录主键，UUID；每轮申请一条',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `apply_round` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '申请轮次，从 1 起；驳回或撤回后再次申请递增',
  `cancel_reason_id` tinyint unsigned NOT NULL COMMENT '→ cancel_reason.cancel_reason_id',
  `cancel_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '补充说明',
  `operator_type` tinyint unsigned NOT NULL COMMENT '发起方：1系统 2物流人员 3网点 4用户',
  `operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发起方ID；系统事件为 NULL',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发起方名称快照',
  `status_before` tinyint NOT NULL COMMENT '取消前运单状态，允许 1待揽收/2已揽收/3运输中/7异常/10已入站',
  `status` tinyint NOT NULL DEFAULT '2' COMMENT '1待生效 2已生效 3已失效',
  `cancelled_at` datetime DEFAULT NULL COMMENT '生效时间；待生效、驳回或撤回时保持 NULL',
  `invalid_reason` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '已失效原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请即入库',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`waybill_cancel_id`),
  UNIQUE KEY `uk_waybill_round` (`waybill_id`,`apply_round`),
  KEY `idx_reason_time` (`cancel_reason_id`,`created_at`),
  KEY `idx_waybill_status` (`waybill_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运单取消记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill_exception`
--

DROP TABLE IF EXISTS `waybill_exception`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill_exception` (
  `waybill_exception_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '异常记录主键 UUID',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `exception_reason_id` tinyint unsigned NOT NULL COMMENT '→ exception_reason.exception_reason_id',
  `exception_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '补充说明',
  `operator_type` tinyint unsigned NOT NULL COMMENT '标记方：1系统 2物流人员 3网点 4用户；系统仅用于到付超时报备',
  `operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标记方ID',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标记方名称快照',
  `status_before` tinyint NOT NULL COMMENT '标记前运单状态',
  `resolved_at` datetime DEFAULT NULL COMMENT '异常解除时间；未解除为 NULL',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生即入库',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`waybill_exception_id`),
  KEY `idx_waybill_time` (`waybill_id`,`created_at`),
  KEY `idx_reason_time` (`exception_reason_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运单异常记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill_pickup_evidence`
--

DROP TABLE IF EXISTS `waybill_pickup_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill_pickup_evidence` (
  `waybill_pickup_evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '取证主键',
  `waybill_id` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `waybill_no` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '运单号快照',
  `photo_path` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '照片相对路径，如 20261119/{uuid}.jpg',
  `staff_id` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '揽收员 → logistics_staff.logistics_staff_id',
  `staff_name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '揽收员姓名快照',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`waybill_pickup_evidence_id`),
  UNIQUE KEY `uk_waybill` (`waybill_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='揽收身份证照片取证';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill_return`
--

DROP TABLE IF EXISTS `waybill_return`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill_return` (
  `waybill_return_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '退回记录主键 UUID',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `return_reason_id` tinyint unsigned NOT NULL COMMENT '→ return_reason.return_reason_id',
  `return_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '补充说明',
  `operator_type` tinyint unsigned NOT NULL COMMENT '发起方：2物流人员 3网点 4用户',
  `operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发起方ID',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '发起方名称快照',
  `status_before` tinyint NOT NULL COMMENT '发起前运单状态，允许 3运输中/4派送中/7异常/10已入站；取消联动为 10',
  `completed_at` datetime DEFAULT NULL COMMENT '退回签收时间，对应状态 9；未签收为 NULL',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发起即入库',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`waybill_return_id`),
  KEY `idx_waybill_time` (`waybill_id`,`created_at`),
  KEY `idx_reason_time` (`return_reason_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运单退回记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `waybill_trace`
--

DROP TABLE IF EXISTS `waybill_trace`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill_trace` (
  `waybill_trace_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '轨迹主键，自增',
  `waybill_id` char(36) COLLATE utf8mb4_general_ci NOT NULL COMMENT '→ waybill.waybill_id',
  `operator_type` tinyint unsigned NOT NULL COMMENT '1系统 2物流人员 3网点 4用户',
  `operator_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作主体ID；系统事件为 NULL',
  `operator_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作者名称快照；系统事件为 NULL',
  `trace_action_id` tinyint unsigned NOT NULL COMMENT '→ trace_action.trace_action_id，表达「在做什么」',
  `status_after` tinyint NOT NULL COMMENT '事件后运单状态；未改变状态的事件填当前状态',
  `biz_status_after` tinyint DEFAULT NULL COMMENT '事件后业务分支：0正常 1已取消 2退回中 3已退回；旧轨迹为 NULL',
  `logistics_site_id` char(36) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '事件发生网点 → logistics_site.logistics_site_id；旧轨迹为 NULL',
  `occurred_at` datetime NOT NULL COMMENT '业务发生时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (`waybill_trace_id`),
  KEY `idx_waybill_time` (`waybill_id`,`occurred_at`),
  KEY `idx_waybill_trace` (`waybill_id`,`waybill_trace_id`)
) ENGINE=InnoDB AUTO_INCREMENT=112 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='运单轨迹表（append-only）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `workbench_audit_log`
--

DROP TABLE IF EXISTS `workbench_audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workbench_audit_log` (
  `workbench_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '审计主键，自增',
  `operator_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作人手机号；登录失败时为提交的手机号',
  `operator_name` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作人姓名快照，登录成功后可取',
  `action` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '动作：LOGIN/LOGIN_DENIED/LOGOUT/HANDOVER_CREATE',
  `target_type` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '目标类型：SESSION/SITE/HANDOVER',
  `target_id` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '目标标识，如网点编码或交接单号',
  `detail` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '补充说明',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`workbench_audit_log_id`),
  KEY `idx_operator_time` (`operator_phone`,`created_at`),
  KEY `idx_action_time` (`action`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='工作台操作审计表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-03 17:05:54
-- MySQL dump 10.13  Distrib 8.4.8, for Win64 (x86_64)
--
-- Host: localhost    Database: fish_logistics
-- ------------------------------------------------------
-- Server version	8.4.8

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `geo_address`
--

/*!40000 ALTER TABLE `geo_address` DISABLE KEYS */;
INSERT INTO `geo_address` (`geo_address_id`, `poi_id`, `poi_name`, `adcode`, `province`, `city`, `district`, `lng`, `lat`, `created_at`, `updated_at`) VALUES ('22222222-2222-2222-2222-222222222201','B0FFFP6VX4','杭州北部软件园','330105','浙江省','杭州市','拱墅区',120.111591,30.336646,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('22222222-2222-2222-2222-222222222202','B0FFFR87G9','厦门跨境电商产业园','350206','福建省','厦门市','湖里区',118.100347,24.519491,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('22222222-2222-2222-2222-222222222203','B0FFFTRUN4','黄龙国际中心','330106','浙江省','杭州市','西湖区',120.127984,30.275405,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('22222222-2222-2222-2222-222222222204','B0FFJUQM7Z','杭州新天地','330105','浙江省','杭州市','拱墅区',120.182121,30.324835,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('22222222-2222-2222-2222-222222222205','B025003000','厦门国贸大厦','350203','福建省','厦门市','思明区',118.119205,24.475567,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('22222222-2222-2222-2222-222222222206','B0FFFWEHO9','枋湖发展中心','350206','福建省','厦门市','湖里区',118.160690,24.509754,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('b787adf9-118a-4383-b929-c662f21d856e','B023B13HV8','梅林小区','330113','浙江省','杭州市','临平区',120.250612,30.424134,'2026-11-12 22:33:51','2026-11-12 22:33:51'),('c47209d4-d586-4f46-8cd5-11ab8c876059','B0LUOMCBYL','衡中教育综合体','350211','福建省','厦门市','集美区',118.041125,24.560025,'2026-11-12 22:34:28','2026-11-12 22:34:28'),('cd0a974d-c707-49f2-bd5a-4522f957b0da','B0FFF2SDIA','大唐世家(杏林南路)','350211','福建省','厦门市','集美区',118.041264,24.559352,'2026-11-12 21:59:48','2026-11-12 21:59:48');
/*!40000 ALTER TABLE `geo_address` ENABLE KEYS */;

--
-- Dumping data for table `logistics_site`
--

/*!40000 ALTER TABLE `logistics_site` DISABLE KEYS */;
INSERT INTO `logistics_site` (`logistics_site_id`, `site_code`, `site_name`, `site_type`, `parent_logistics_site_id`, `geo_address_id`, `detail_addr`, `contact_phone`, `leader_name`, `logistics_staff_id`, `enabled`, `created_at`, `updated_at`) VALUES ('11111111-1111-1111-1111-111111111101','HZ-ZZ','杭州转运中心',2,NULL,'22222222-2222-2222-2222-222222222201','北部软件园 A 区 1 号库',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('11111111-1111-1111-1111-111111111102','XM-ZZ','厦门转运中心',2,NULL,'22222222-2222-2222-2222-222222222202','跨境电商产业园 3 号库',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('11111111-1111-1111-1111-111111111103','HZ-XH','杭州西湖营业网点',1,'11111111-1111-1111-1111-111111111101','22222222-2222-2222-2222-222222222203','黄龙国际中心 A 座 1 层',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('11111111-1111-1111-1111-111111111104','HZ-GS','杭州拱墅营业网点',1,'11111111-1111-1111-1111-111111111101','22222222-2222-2222-2222-222222222204','杭州新天地商务中心 1 层',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('11111111-1111-1111-1111-111111111105','XM-SM','厦门思明营业网点',1,'11111111-1111-1111-1111-111111111102','22222222-2222-2222-2222-222222222205','国贸大厦 1 层',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('11111111-1111-1111-1111-111111111106','XM-HL','厦门湖里营业网点',1,'11111111-1111-1111-1111-111111111102','22222222-2222-2222-2222-222222222206','枋湖发展中心 1 层',NULL,NULL,NULL,1,'2026-11-12 11:08:42','2026-11-12 11:08:42');
/*!40000 ALTER TABLE `logistics_site` ENABLE KEYS */;

--
-- Dumping data for table `logistics_site_area`
--

/*!40000 ALTER TABLE `logistics_site_area` DISABLE KEYS */;
INSERT INTO `logistics_site_area` (`logistics_site_area_id`, `logistics_site_id`, `adcode`, `created_at`, `updated_at`) VALUES (1,'11111111-1111-1111-1111-111111111103','330106','2026-11-12 11:08:42','2026-11-12 11:08:42'),(2,'11111111-1111-1111-1111-111111111104','330105','2026-11-12 11:08:42','2026-11-12 11:08:42'),(3,'11111111-1111-1111-1111-111111111105','350203','2026-11-12 11:08:42','2026-11-12 11:08:42'),(4,'11111111-1111-1111-1111-111111111106','350206','2026-11-12 11:08:42','2026-11-12 11:08:42'),(5,'11111111-1111-1111-1111-111111111104','330113','2026-11-13 11:12:33','2026-11-13 11:12:33'),(6,'11111111-1111-1111-1111-111111111106','350211','2026-11-13 11:12:33','2026-11-13 11:12:33');
/*!40000 ALTER TABLE `logistics_site_area` ENABLE KEYS */;

--
-- Dumping data for table `transport_line`
--

/*!40000 ALTER TABLE `transport_line` DISABLE KEYS */;
INSERT INTO `transport_line` (`transport_line_id`, `line_code`, `origin_site_id`, `dest_site_id`, `line_type`, `transit_hours`, `enabled`, `created_at`, `updated_at`) VALUES ('33333333-3333-3333-3333-333333333301','ZL-HZ-XH-ZZ','11111111-1111-1111-1111-111111111103','11111111-1111-1111-1111-111111111101',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333302','ZL-HZ-ZZ-XH','11111111-1111-1111-1111-111111111101','11111111-1111-1111-1111-111111111103',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333303','ZL-HZ-GS-ZZ','11111111-1111-1111-1111-111111111104','11111111-1111-1111-1111-111111111101',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333304','ZL-HZ-ZZ-GS','11111111-1111-1111-1111-111111111101','11111111-1111-1111-1111-111111111104',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333305','ZL-XM-SM-ZZ','11111111-1111-1111-1111-111111111105','11111111-1111-1111-1111-111111111102',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333306','ZL-XM-ZZ-SM','11111111-1111-1111-1111-111111111102','11111111-1111-1111-1111-111111111105',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333307','ZL-XM-HL-ZZ','11111111-1111-1111-1111-111111111106','11111111-1111-1111-1111-111111111102',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333308','ZL-XM-ZZ-HL','11111111-1111-1111-1111-111111111102','11111111-1111-1111-1111-111111111106',1,2,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333309','GX-HZ-XM','11111111-1111-1111-1111-111111111101','11111111-1111-1111-1111-111111111102',2,12,1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('33333333-3333-3333-3333-333333333310','GX-XM-HZ','11111111-1111-1111-1111-111111111102','11111111-1111-1111-1111-111111111101',2,12,1,'2026-11-12 11:08:42','2026-11-12 11:08:42');
/*!40000 ALTER TABLE `transport_line` ENABLE KEYS */;

--
-- Dumping data for table `route_rule`
--

/*!40000 ALTER TABLE `route_rule` DISABLE KEYS */;
INSERT INTO `route_rule` (`route_rule_id`, `current_site_id`, `dest_adcode_prefix`, `transport_line_id`, `enabled`, `created_at`, `updated_at`) VALUES ('44444444-4444-4444-4444-444444444401','11111111-1111-1111-1111-111111111101','3502','33333333-3333-3333-3333-333333333309',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444402','11111111-1111-1111-1111-111111111101','330105','33333333-3333-3333-3333-333333333304',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444403','11111111-1111-1111-1111-111111111101','330106','33333333-3333-3333-3333-333333333302',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444404','11111111-1111-1111-1111-111111111102','3301','33333333-3333-3333-3333-333333333310',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444405','11111111-1111-1111-1111-111111111102','350203','33333333-3333-3333-3333-333333333306',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444406','11111111-1111-1111-1111-111111111102','350206','33333333-3333-3333-3333-333333333308',1,'2026-11-12 11:08:42','2026-11-12 11:08:42'),('44444444-4444-4444-4444-444444444407','11111111-1111-1111-1111-111111111101','330113','33333333-3333-3333-3333-333333333304',1,'2026-11-13 11:12:33','2026-11-13 11:12:33'),('44444444-4444-4444-4444-444444444408','11111111-1111-1111-1111-111111111102','350211','33333333-3333-3333-3333-333333333308',1,'2026-11-13 11:12:33','2026-11-13 11:12:33');
/*!40000 ALTER TABLE `route_rule` ENABLE KEYS */;

--
-- Dumping data for table `item_category`
--

/*!40000 ALTER TABLE `item_category` DISABLE KEYS */;
INSERT INTO `item_category` (`item_category_id`, `category_name`, `enabled`) VALUES (1,'文件证件',1),(2,'食品',1),(3,'数码产品',1),(4,'服饰鞋帽',1),(5,'日用品',1),(6,'其他',1),(7,'??????2',0);
/*!40000 ALTER TABLE `item_category` ENABLE KEYS */;

--
-- Dumping data for table `trace_action`
--

/*!40000 ALTER TABLE `trace_action` DISABLE KEYS */;
INSERT INTO `trace_action` (`trace_action_id`, `action_name`) VALUES (11,'他人代收'),(2,'到达网点/转运中心'),(8,'取消'),(7,'异常'),(13,'异常解除'),(5,'投递失败'),(1,'揽收'),(6,'本人签收'),(4,'派送中'),(3,'离开网点/转运中心'),(14,'进入网点/转运中心'),(9,'退回'),(10,'退回签收'),(12,'驿站签收');
/*!40000 ALTER TABLE `trace_action` ENABLE KEYS */;

--
-- Dumping data for table `cancel_reason`
--

/*!40000 ALTER TABLE `cancel_reason` DISABLE KEYS */;
INSERT INTO `cancel_reason` (`cancel_reason_id`, `reason_name`, `enabled`) VALUES (1,'用户主动取消（不需要了）',1),(2,'信息填写错误（地址/电话）',1),(3,'重复下单',1),(4,'超时未揽收',1),(5,'违禁品/非法物品',1),(6,'超区无法揽收',1),(7,'其他',1),(8,'支付超时未支付',1);
/*!40000 ALTER TABLE `cancel_reason` ENABLE KEYS */;

--
-- Dumping data for table `exception_reason`
--

/*!40000 ALTER TABLE `exception_reason` DISABLE KEYS */;
INSERT INTO `exception_reason` (`exception_reason_id`, `reason_name`, `enabled`) VALUES (1,'违禁品/非法物品',1),(2,'超区无法派送',1),(3,'地址不详',1),(4,'联系不上收件人',1),(5,'包装破损',1),(6,'重量异常',1),(7,'长期无人受理（空头物流）',1),(8,'到付超时未付',1),(9,'其他',1);
/*!40000 ALTER TABLE `exception_reason` ENABLE KEYS */;

--
-- Dumping data for table `return_reason`
--

/*!40000 ALTER TABLE `return_reason` DISABLE KEYS */;
INSERT INTO `return_reason` (`return_reason_id`, `reason_name`, `enabled`) VALUES (1,'收件人拒收',1),(2,'地址不详无法投递',1),(3,'多次投递失败',1),(4,'到付拒付',1),(5,'违禁品退回',1),(6,'其他',1),(7,'运单取消退回',1);
/*!40000 ALTER TABLE `return_reason` ENABLE KEYS */;

--
-- Dumping data for table `freight_relation`
--

/*!40000 ALTER TABLE `freight_relation` DISABLE KEYS */;
INSERT INTO `freight_relation` (`freight_relation_id`, `relation_name`) VALUES (1,'同城'),(2,'省内'),(3,'跨省');
/*!40000 ALTER TABLE `freight_relation` ENABLE KEYS */;

--
-- Dumping data for table `price_rule`
--

/*!40000 ALTER TABLE `price_rule` DISABLE KEYS */;
INSERT INTO `price_rule` (`price_rule_id`, `freight_relation_id`, `first_weight`, `first_price`, `extra_unit`, `extra_price`, `enabled`, `created_at`, `updated_at`) VALUES (1,1,1.000,8.00,0.500,2.00,1,'2026-11-09 15:03:19','2026-11-09 15:03:19'),(2,2,1.000,10.00,0.500,3.00,1,'2026-11-09 15:03:19','2026-11-09 15:03:19'),(3,3,1.000,12.00,0.500,5.00,1,'2026-11-09 15:03:19','2026-11-09 15:03:19');
/*!40000 ALTER TABLE `price_rule` ENABLE KEYS */;

--
-- Dumping data for table `insurance_rule`
--

/*!40000 ALTER TABLE `insurance_rule` DISABLE KEYS */;
INSERT INTO `insurance_rule` (`insurance_rule_id`, `rate`, `min_fee`, `max_declared_value`, `enabled`, `created_at`, `updated_at`) VALUES (1,0.0050,1.00,NULL,1,'2026-11-09 15:03:19','2026-11-09 15:03:19');
/*!40000 ALTER TABLE `insurance_rule` ENABLE KEYS */;

--
-- Dumping data for table `staff_seq`
--

/*!40000 ALTER TABLE `staff_seq` DISABLE KEYS */;
INSERT INTO `staff_seq` (`seq_name`, `current_seq`, `updated_at`) VALUES ('STAFF',16,'2026-11-17 09:46:05');
/*!40000 ALTER TABLE `staff_seq` ENABLE KEYS */;

--
-- Dumping data for table `biz_seq`
--

/*!40000 ALTER TABLE `biz_seq` DISABLE KEYS */;
INSERT INTO `biz_seq` (`biz`, `seq_date`, `current_seq`, `updated_at`) VALUES ('HANDOVER','2026-11-16',2,'2026-11-16 20:03:43'),('HANDOVER','2026-11-17',2,'2026-11-17 10:16:52'),('HANDOVER','2026-11-19',8,'2026-11-19 10:41:00'),('HANDOVER','2026-11-23',3,'2026-11-23 14:42:03'),('HANDOVER','2026-11-26',4,'2026-11-26 09:55:08'),('HANDOVER','2026-11-30',3,'2026-11-30 14:18:39'),('HANDOVER','2026-12-01',3,'2026-12-01 10:32:03'),('WAYBILL','2026-11-13',1,'2026-11-13 11:13:24'),('WAYBILL','2026-11-16',2,'2026-11-16 20:01:51'),('WAYBILL','2026-11-19',3,'2026-11-19 11:15:53'),('WAYBILL','2026-11-23',3,'2026-11-23 14:20:27'),('WAYBILL','2026-11-30',6,'2026-11-30 14:14:44'),('WAYBILL','2026-12-01',3,'2026-12-01 10:25:06');
/*!40000 ALTER TABLE `biz_seq` ENABLE KEYS */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-03 17:05:55
