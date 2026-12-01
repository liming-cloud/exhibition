-- =====================================================================
-- 回滚 005 · 删除展会主办单位/举办周期/图集字段和顾问负责大洲（Issue #55）
--
-- 后台填写的主办单位、举办周期、图集和顾问大洲会被删除，回滚前先备份。
-- =====================================================================

SET NAMES utf8mb4;

ALTER TABLE `exhibition_detail`
  DROP COLUMN `organizer`,
  DROP COLUMN `cycle`,
  DROP COLUMN `gallery`;

ALTER TABLE `consultant`
  DROP COLUMN `continents`;
