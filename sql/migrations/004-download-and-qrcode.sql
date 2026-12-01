-- =====================================================================
-- 004 · 资料下载、微信二维码后台维护（Issue #36）
--
-- 1. 新建 download_file：后台上传、官网提供下载的文件（如全球海外项目表）
-- 2. contact_info 新增 wechat_qrcode：后台上传的微信二维码，为空时官网显示默认二维码
--
-- 可重复执行：字段、表已存在时跳过。只加字段和表，旧版后端仍可运行；
-- 含 #36 的后端读取 wechat_qrcode，须先执行本迁移再部署。
-- 回滚：004-download-and-qrcode.rollback.sql
-- =====================================================================

SET NAMES utf8mb4;

-- 1. 资料下载
CREATE TABLE IF NOT EXISTS `download_file` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '显示名，下载时作为文件名',
  `file_path` varchar(255) NOT NULL COMMENT '相对上传目录的路径（随机文件名）',
  `original_name` varchar(255) DEFAULT NULL COMMENT '上传时的原始文件名',
  `file_size` bigint NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用，停用后官网不显示',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资料下载';

-- 2. 微信二维码（MySQL 8.0 不支持 ADD COLUMN IF NOT EXISTS，先查再加）
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'contact_info' AND COLUMN_NAME = 'wechat_qrcode') = 0,
  'ALTER TABLE `contact_info`
     ADD COLUMN `wechat_qrcode` varchar(255) DEFAULT NULL COMMENT ''微信二维码（相对上传目录的路径）'' AFTER `email`',
  'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
