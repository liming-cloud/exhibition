-- =====================================================================
-- 003 · 后台管理员账号（Issue #59）
--
-- 新建 admin_account：密码哈希存数据库，后台可自助修改密码。
-- 表里没有 ADMIN_USERNAME 对应的记录时，后端启动时用 .env 的 ADMIN_PASSWORD_HASH 写入一条。
--
-- 可重复执行：表已存在时跳过。没执行时含 #59 的后端能启动，但后台无法登录。
-- 回滚：003-admin-account.rollback.sql
-- =====================================================================

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `admin_account` (
  `username` varchar(50) NOT NULL COMMENT '用户名，对应 .env 的 ADMIN_USERNAME',
  `password_hash` varchar(100) NOT NULL COMMENT '密码的 BCrypt 哈希',
  `token_version` int NOT NULL DEFAULT 0 COMMENT '令牌版本，改密码时加 1，旧令牌随之失效',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台管理员账号';
