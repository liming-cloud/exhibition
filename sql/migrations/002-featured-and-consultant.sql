-- =====================================================================
-- 002 · 主推展会、多顾问联系人（Issue #5）
--
-- 1. exhibition_detail 新增 featured（主推，默认否）、cover_url（封面图）、summary（一句话介绍）
-- 2. 新建 consultant（顾问联系人）
--
-- 可重复执行：字段、表已存在时跳过。只加字段和表，旧版后端仍可运行。
-- 回滚：002-featured-and-consultant.rollback.sql
-- =====================================================================

SET NAMES utf8mb4;

-- 1. 展会主推、封面、简介（MySQL 8.0 不支持 ADD COLUMN IF NOT EXISTS，先查再加）
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'exhibition_detail' AND COLUMN_NAME = 'featured') = 0,
  'ALTER TABLE `exhibition_detail`
     ADD COLUMN `featured` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''主推展会'' AFTER `exhibition_type`,
     ADD COLUMN `cover_url` varchar(255) DEFAULT NULL COMMENT ''封面图'' AFTER `featured`,
     ADD COLUMN `summary` varchar(200) DEFAULT NULL COMMENT ''一句话介绍'' AFTER `cover_url`',
  'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 顾问联系人
CREATE TABLE IF NOT EXISTS `consultant` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `title` varchar(50) NOT NULL COMMENT '负责区域，如「欧洲展会顾问」',
  `phone` varchar(30) NOT NULL COMMENT '电话',
  `wechat` varchar(50) DEFAULT NULL COMMENT '微信号',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='顾问联系人';
