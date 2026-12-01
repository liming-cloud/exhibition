-- =====================================================================
-- 005 · 展会结构化字段、顾问负责大洲（Issue #55）
--
-- 1. exhibition_detail 新增 organizer（主办单位）、cycle（举办周期）、gallery（展会图片，JSON 数组）
-- 2. consultant 新增 continents（负责大洲编码，JSON 数组，取值为 global_area.continent_code；为空是通用顾问）
--
-- 可重复执行：字段已存在时跳过。只加可空字段，旧版后端仍可运行；旧数据不迁移。
-- 回滚：005-exhibition-structure-and-consultant-region.rollback.sql
-- =====================================================================

SET NAMES utf8mb4;

-- 1. 展会主办单位、举办周期、图集（MySQL 8.0 不支持 ADD COLUMN IF NOT EXISTS，先查再加）
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'exhibition_detail' AND COLUMN_NAME = 'organizer') = 0,
  'ALTER TABLE `exhibition_detail`
     ADD COLUMN `organizer` varchar(100) DEFAULT NULL COMMENT ''主办单位'' AFTER `summary`,
     ADD COLUMN `cycle` varchar(50) DEFAULT NULL COMMENT ''举办周期，如「每年一届」'' AFTER `organizer`,
     ADD COLUMN `gallery` text COMMENT ''展会图片（相对上传目录的路径，JSON 数组）'' AFTER `cycle`',
  'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 顾问负责大洲
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'consultant' AND COLUMN_NAME = 'continents') = 0,
  'ALTER TABLE `consultant`
     ADD COLUMN `continents` varchar(100) DEFAULT NULL COMMENT ''负责大洲编码（JSON 数组），为空是通用顾问'' AFTER `wechat`',
  'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
