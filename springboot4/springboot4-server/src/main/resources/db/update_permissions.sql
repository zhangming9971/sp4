-- ========== 更新权限表数据 ==========
-- 根据 views 目录结构，更新权限表中的菜单和按钮权限
-- 路径格式规范：
--   - 父菜单（顶级菜单）：使用绝对路径，带开头的 /（如 /system, /h5, /agent）
--   - 子菜单：使用相对路径，不带开头的 /（如 system/user, h5/user, agent/list）
-- 组件路径格式：相对于 views 目录的路径，不带 .vue 扩展名（如 system/user/index）
--
-- 菜单分组说明：
--   系统管理下细分为：
--     1. 组织架构（用户、角色、权限、部门、租户）- sort: 1-5
--     2. 基础配置（字典、配置）- sort: 20-21
--     3. 高级配置（缓存、翻译）- sort: 30-31
--     4. 日志管理（操作日志、访问日志、错误日志、登录日志、慢SQL日志）- sort: 40-44
--     5. 风险监控（登录风险记录、登录风险配置）- sort: 50-51
--     6. 安全策略（IP限制、2FA）- sort: 60-61

-- ========== 确保 sys_role_permission 表存在 ==========
-- 如果表不存在，创建表（防止 update_permissions.sql 在 schema.sql 之前执行）
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ========== 系统管理 - 组织架构模块 ==========
SET @system_menu_id = (SELECT id FROM sys_permission WHERE code = 'system' AND deleted = 0 LIMIT 1);

-- 1. 用户管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '用户管理', 'system:user', 1, 'system/user', 'system/user/index', 'user', 1, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @user_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:user' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '查询用户', 'system:user:query', 2, 1, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '新增用户', 'system:user:add', 2, 2, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '编辑用户', 'system:user:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '删除用户', 'system:user:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 角色管理（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '角色管理', 'system:role', 1, 'system/role', 'system/role/index', 'peoples', 2, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @role_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:role' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '查询角色', 'system:role:query', 2, 1, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '新增角色', 'system:role:add', 2, 2, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '编辑角色', 'system:role:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '删除角色', 'system:role:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 3. 权限管理（sort=3）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '权限管理', 'system:permission', 1, 'system/permission', 'system/permission/index', 'lock', 3, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @permission_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:permission' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '查询权限', 'system:permission:query', 2, 1, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '新增权限', 'system:permission:add', 2, 2, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '编辑权限', 'system:permission:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '删除权限', 'system:permission:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 4. 部门管理（sort=4）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '部门管理', 'system:dept', 1, 'system/dept', 'system/dept/index', 'OfficeBuilding', 4, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @dept_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:dept' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '查询部门', 'system:dept:query', 2, 1, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '新增部门', 'system:dept:add', 2, 2, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '编辑部门', 'system:dept:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '删除部门', 'system:dept:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 5. 租户管理（sort=5）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '租户管理', 'system:tenant', 1, 'system/tenant', 'system/tenant/index', 'OfficeBuilding', 5, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @tenant_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:tenant' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '查询租户', 'system:tenant:query', 2, 1, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '新增租户', 'system:tenant:add', 2, 2, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '编辑租户', 'system:tenant:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '删除租户', 'system:tenant:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 系统管理 - 基础配置模块 ==========

-- 1. 字典管理（sort=20）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '字典管理', 'system:dict', 1, 'system/dict', 'system/dict/index', 'dict', 20, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @dict_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:dict' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '查询字典', 'system:dict:query', 2, 1, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '新增字典', 'system:dict:add', 2, 2, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '编辑字典', 'system:dict:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '删除字典', 'system:dict:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 配置管理（sort=21）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '配置管理', 'system:config', 1, 'system/config', 'system/config/index', 'setting', 21, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @config_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:config' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '查询配置', 'system:config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '新增配置', 'system:config:add', 2, 2, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '编辑配置', 'system:config:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '删除配置', 'system:config:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 系统管理 - 高级配置模块 ==========

-- 1. 缓存管理（sort=30）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '缓存管理', 'system:cache', 1, 'system/cache', 'system/cache/index', 'Box', 30, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @cache_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:cache' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @cache_menu_id, '查询缓存', 'system:cache:query', 2, 1, 1, 0, 0, 1, 0 WHERE @cache_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @cache_menu_id, '删除缓存', 'system:cache:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @cache_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 翻译消息（sort=31）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '翻译消息', 'system:translate', 1, 'system/translate-message', 'system/translate-message/index', 'Document', 31, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @translate_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:translate' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '查询翻译消息', 'system:translate:query', 2, 1, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '新增翻译消息', 'system:translate:add', 2, 2, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '编辑翻译消息', 'system:translate:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '删除翻译消息', 'system:translate:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 系统管理 - 日志管理模块 ==========

-- 1. 操作日志（sort=40）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '操作日志', 'system:log:operate', 1, 'logs/operate', 'logs/operate/index', 'Document', 40, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @operate_log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log:operate' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @operate_log_menu_id, '查询操作日志', 'system:log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @operate_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @operate_log_menu_id, '删除操作日志', 'system:log:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @operate_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 访问日志（sort=41）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '访问日志', 'system:log:access', 1, 'logs/access', 'logs/access/index', 'Document', 41, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @access_log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log:access' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @access_log_menu_id, '查询访问日志', 'system:log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @access_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @access_log_menu_id, '删除访问日志', 'system:log:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @access_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 3. 错误日志（sort=42）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '错误日志', 'system:log:error', 1, 'logs/error', 'logs/error/index', 'Document', 42, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @error_log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log:error' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @error_log_menu_id, '查询错误日志', 'system:log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @error_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @error_log_menu_id, '编辑错误日志', 'system:log:edit', 2, 2, 1, 0, 0, 1, 0 WHERE @error_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @error_log_menu_id, '删除错误日志', 'system:log:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @error_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

SET @log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '查询日志', 'system:log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '编辑日志', 'system:log:edit', 2, 2, 1, 0, 0, 1, 0 WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '删除日志', 'system:log:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 4. 登录日志（sort=43）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '登录日志', 'system:login-log', 1, 'logs/login', 'logs/login/index', 'Document', 43, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @login_log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:login-log' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_log_menu_id, '查询登录日志', 'system:login-log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @login_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_log_menu_id, '删除登录日志', 'system:login-log:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @login_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 5. 慢SQL日志（sort=44）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '慢SQL日志', 'system:slow-sql-log', 1, 'logs/slow-sql', 'logs/slow-sql/index', 'Document', 44, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @slow_sql_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:slow-sql-log' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @slow_sql_menu_id, '查询慢SQL日志', 'system:slow-sql-log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @slow_sql_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @slow_sql_menu_id, '删除慢SQL日志', 'system:slow-sql-log:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @slow_sql_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
-- 注意：慢SQL日志页面使用 system:log:query 和 system:log:delete 权限，这里也添加对应的权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @slow_sql_menu_id, '查询慢SQL日志（兼容）', 'system:log:query', 2, 3, 1, 0, 0, 1, 0 WHERE @slow_sql_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @slow_sql_menu_id, '删除慢SQL日志（兼容）', 'system:log:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @slow_sql_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 系统管理 - 风险监控模块 ==========

-- 1. 登录风险记录（sort=50）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '登录风险记录', 'system:login-risk', 1, 'logs/login-risk', 'logs/login-risk/index', 'Warning', 50, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @login_risk_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:login-risk' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 system:risk-log 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '查询风险记录', 'system:risk-log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '处理风险记录', 'system:risk-log:handle', 2, 2, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '删除风险记录', 'system:risk-log:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 登录风险配置（sort=51）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '登录风险配置', 'system:login-risk-config', 1, 'system/login-risk-config', 'system/login-risk-config/index', 'Setting', 51, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @login_risk_config_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:login-risk-config' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 system:risk-config 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '查询风险配置', 'system:risk-config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '新增风险配置', 'system:risk-config:create', 2, 2, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '更新风险配置', 'system:risk-config:update', 2, 3, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '删除风险配置', 'system:risk-config:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 系统管理 - 安全策略模块 ==========

-- 1. 用户IP登录限制（sort=60）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '用户IP登录限制', 'system:ip-limit', 1, 'system/user-ip-limit', 'system/user-ip-limit/index', 'Lock', 60, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @ip_limit_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:ip-limit' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '查询IP限制', 'system:ip-limit:query', 2, 1, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '新增IP限制', 'system:ip-limit:create', 2, 2, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '更新IP限制', 'system:ip-limit:update', 2, 3, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '删除IP限制', 'system:ip-limit:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 2FA管理（sort=61）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '2FA管理', 'system:2fa', 1, 'system/user-2fa', 'system/user-2fa/index', 'Key', 61, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @2fa_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:2fa' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @2fa_menu_id, '管理2FA', 'system:2fa:manage', 2, 1, 1, 0, 0, 1, 0 WHERE @2fa_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== H5管理模块 ==========
SET @h5_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5' AND deleted = 0 LIMIT 1);

-- 1. H5用户管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5用户管理', 'h5:user', 1, 'h5/user', 'h5/user/index', 'user', 1, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @h5_user_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '查询H5用户', 'h5:user:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '新增H5用户', 'h5:user:add', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '编辑H5用户', 'h5:user:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '删除H5用户', 'h5:user:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. H5用户详情管理（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5用户详情管理', 'h5:user-profile', 1, 'h5/user-profile', 'h5/user-profile/index', 'Document', 2, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @h5_user_profile_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user-profile' AND deleted = 0 LIMIT 1);
-- 注意：H5用户详情页面使用 h5:user 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '查询用户详情', 'h5:user:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '新增用户详情', 'h5:user:add', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '编辑用户详情', 'h5:user:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '删除用户详情', 'h5:user:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 3. H5登录日志（sort=3）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5登录日志', 'h5:user:login-log', 1, 'logs/h5-login', 'logs/h5-login/index', 'Document', 3, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @h5_login_log_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user:login-log' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_login_log_menu_id, '查询H5登录日志', 'h5:user:login-log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_login_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_login_log_menu_id, '删除H5登录日志', 'h5:user:login-log:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_login_log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 代理管理模块 ==========
SET @agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent' AND deleted = 0 LIMIT 1);

-- 1. 代理管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '代理管理', 'agent:list', 1, 'agent/list', 'agent/index', 'connection', 1, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @agent_list_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:list' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 agent:query, agent:add, agent:edit, agent:delete 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '查询代理', 'agent:query', 2, 1, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '新增代理', 'agent:add', 2, 2, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '编辑代理', 'agent:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '删除代理', 'agent:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 2. 用户代理关系（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '用户代理关系', 'agent:user-agent', 1, 'agent/user-agent', 'userAgent/index', 'link', 2, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`);

SET @user_agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:user-agent' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 user-agent:query, user-agent:add, user-agent:delete 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '查询用户代理关系', 'user-agent:query', 2, 1, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '新增用户代理关系', 'user-agent:add', 2, 2, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '删除用户代理关系', 'user-agent:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========== 确保超级管理员拥有所有权限 ==========
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.deleted = 0
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- ========== 完成提示 ==========
SELECT '权限数据更新完成！所有菜单和按钮权限已根据 views 目录结构同步。' AS message;
