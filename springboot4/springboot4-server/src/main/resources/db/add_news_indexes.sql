-- ========== 为 h5_news 表添加组合索引 ==========
-- 用于优化查询性能，满足 IllegalSQLInnerInterceptor 的要求
-- 
-- 执行说明：
-- 1. 如果索引已存在，会报错 "Duplicate key name"，可以忽略
-- 2. 如果报错，可以先执行删除索引的 SQL，然后再执行添加索引的 SQL
-- 3. MySQL 8.0+ 可以使用 CREATE INDEX IF NOT EXISTS 语法（见文件末尾）

-- 方式1：直接添加索引（如果已存在会报错，可以忽略）
-- 组合索引：deleted + publish_status（最常用的查询组合）
ALTER TABLE `h5_news` 
ADD INDEX `idx_deleted_publish_status` (`deleted`, `publish_status`);

-- 组合索引：deleted + publish_status + publish_time（带时间筛选的查询）
ALTER TABLE `h5_news` 
ADD INDEX `idx_deleted_publish_status_time` (`deleted`, `publish_status`, `publish_time`);

-- 组合索引：deleted + category_id + publish_status（分类查询）
ALTER TABLE `h5_news` 
ADD INDEX `idx_deleted_category_status` (`deleted`, `category_id`, `publish_status`);

-- ========== 如果索引已存在，先删除再添加 ==========
-- 如果上面的语句报错 "Duplicate key name"，可以先执行以下删除语句：

-- DROP INDEX `idx_deleted_publish_status` ON `h5_news`;
-- DROP INDEX `idx_deleted_publish_status_time` ON `h5_news`;
-- DROP INDEX `idx_deleted_category_status` ON `h5_news`;

-- ========== MySQL 8.0+ 推荐使用以下语法（支持 IF NOT EXISTS）==========
-- CREATE INDEX IF NOT EXISTS `idx_deleted_publish_status` ON `h5_news` (`deleted`, `publish_status`);
-- CREATE INDEX IF NOT EXISTS `idx_deleted_publish_status_time` ON `h5_news` (`deleted`, `publish_status`, `publish_time`);
-- CREATE INDEX IF NOT EXISTS `idx_deleted_category_status` ON `h5_news` (`deleted`, `category_id`, `publish_status`);

