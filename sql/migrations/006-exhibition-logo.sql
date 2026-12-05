-- =====================================================================
-- 006 · 展会 Logo（Issue #73）
--
-- exhibition_detail 新增 logo_url（展会 Logo，显示在官网展会列表左侧）
--
-- 可重复执行：字段已存在时跳过。只加可空字段，旧版后端仍可运行；旧数据不迁移。
-- 回滚：006-exhibition-logo.rollback.sql
-- =====================================================================

SET NAMES utf8mb4;

SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'exhibition_detail' AND COLUMN_NAME = 'logo_url') = 0,
  'ALTER TABLE `exhibition_detail`
     ADD COLUMN `logo_url` varchar(255) DEFAULT NULL COMMENT ''展会 Logo'' AFTER `cover_url`',
  'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
