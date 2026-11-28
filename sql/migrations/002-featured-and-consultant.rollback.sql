-- =====================================================================
-- 回滚 002 · 删除展会主推/封面/简介字段和顾问表（Issue #5）
--
-- 后台填写的主推标记、封面、简介和全部顾问会被删除，回滚前先备份。
-- =====================================================================

SET NAMES utf8mb4;

ALTER TABLE `exhibition_detail`
  DROP COLUMN `featured`,
  DROP COLUMN `cover_url`,
  DROP COLUMN `summary`;

DROP TABLE IF EXISTS `consultant`;
