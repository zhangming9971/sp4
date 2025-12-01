-- ========== 清空并重新插入权限数据脚本 ==========
-- 此脚本会清空所有权限数据（包括角色权限关联），然后重新插入完整的权限数据
-- 注意：执行此脚本会删除所有现有的权限配置，请谨慎使用！
-- 
-- 更新日期：2025-11-30
-- 版本：v1.0
-- 说明：包含系统管理、H5管理、代理管理、资金管理等所有模块的完整菜单和权限配置
-- 
-- 路径格式规范：
--   - 父菜单（顶级菜单）：使用绝对路径，带开头的 /（如 /system, /h5, /agent, /fund）
--   - 子菜单：使用相对路径，不带开头的 /（如 system/user, h5/user, agent/list）
-- 组件路径格式：相对于 views 目录的路径，不带 .vue 扩展名（如 system/user/index）
--
-- 菜单分组说明：
--   系统管理（/system）下细分为：
--     1. 组织架构（用户、角色、权限、部门、租户）- sort: 1-5
--     2. 基础配置（字典、配置）- sort: 20-21
--     3. 高级配置（缓存、翻译）- sort: 30-31
--     4. 日志管理（父菜单，包含：操作日志、访问日志、错误日志、登录日志、慢SQL日志、登录风险日志）- sort: 40
--     5. 风险监控（父菜单，包含：登录风险记录、登录风险配置）- sort: 50
--     6. 安全策略（父菜单，包含：IP限制、2FA）- sort: 60
--   H5管理（/h5）下细分为：
--     1. H5用户管理 - sort: 1
--     2. H5用户详情管理 - sort: 2
--     3. H5页面配置 - sort: 3
--   代理管理（/agent）下细分为：
--     1. 代理管理 - sort: 1
--     2. 用户代理关系 - sort: 2
--   资金管理（/fund）下细分为：
--     1. 资金类型配置 - sort: 1
--     2. 用户资金账户 - sort: 2
--     3. 充值申请 - sort: 3
--     4. 提现申请 - sort: 4
--     5. 资金划转申请 - sort: 5
--     6. 汇率管理 - sort: 6
--     7. 资金操作 - sort: 7
--     8. 资金记录 - sort: 8
--     9. 资金配置管理 - sort: 9

-- ========== 第一步：清空角色权限关联表 ==========
DELETE FROM `sys_role_permission`;

-- ========== 第二步：清空权限表 ==========
DELETE FROM `sys_permission`;

-- ========== 第三步：重新插入顶级菜单 ==========

-- 1. 系统管理（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, '系统管理', 'system', 1, '/system', 'Layout', 'system', 1, 1, 1, 0, 1, 0);

-- 2. H5管理（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, 'H5管理', 'h5', 1, '/h5', 'Layout', 'mobile', 2, 1, 1, 0, 1, 0);

-- 3. 代理管理（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, '代理管理', 'agent', 1, '/agent', 'Layout', 'connection', 3, 1, 1, 0, 1, 0);

-- ========== 第四步：获取顶级菜单ID ==========
SET @system_menu_id = (SELECT id FROM sys_permission WHERE code = 'system' LIMIT 1);
SET @h5_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5' LIMIT 1);
SET @agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent' LIMIT 1);

-- ========== 第五步：系统管理 - 组织架构模块 ==========
-- 组织架构模块用于管理系统用户、角色、权限、部门和租户等基础数据

-- 1. 用户管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '用户管理', 'system:user', 1, 'system/user', 'system/user/index', 'user', 1, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @user_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:user' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '查询用户', 'system:user:query', 2, 1, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '新增用户', 'system:user:add', 2, 2, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '编辑用户', 'system:user:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '删除用户', 'system:user:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @user_menu_id IS NOT NULL;

-- 2. 角色管理（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '角色管理', 'system:role', 1, 'system/role', 'system/role/index', 'peoples', 2, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @role_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:role' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '查询角色', 'system:role:query', 2, 1, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '新增角色', 'system:role:add', 2, 2, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '编辑角色', 'system:role:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '删除角色', 'system:role:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @role_menu_id IS NOT NULL;

-- 3. 权限管理（sort=3）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '权限管理', 'system:permission', 1, 'system/permission', 'system/permission/index', 'lock', 3, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @permission_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:permission' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '查询权限', 'system:permission:query', 2, 1, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '新增权限', 'system:permission:add', 2, 2, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '编辑权限', 'system:permission:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '删除权限', 'system:permission:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @permission_menu_id IS NOT NULL;

-- 4. 部门管理（sort=4）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '部门管理', 'system:dept', 1, 'system/dept', 'system/dept/index', 'OfficeBuilding', 4, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @dept_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:dept' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '查询部门', 'system:dept:query', 2, 1, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '新增部门', 'system:dept:add', 2, 2, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '编辑部门', 'system:dept:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dept_menu_id, '删除部门', 'system:dept:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @dept_menu_id IS NOT NULL;

-- 5. 租户管理（sort=5）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '租户管理', 'system:tenant', 1, 'system/tenant', 'system/tenant/index', 'OfficeBuilding', 5, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @tenant_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:tenant' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '查询租户', 'system:tenant:query', 2, 1, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '新增租户', 'system:tenant:add', 2, 2, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '编辑租户', 'system:tenant:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @tenant_menu_id, '删除租户', 'system:tenant:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @tenant_menu_id IS NOT NULL;

-- ========== 第六步：系统管理 - 基础配置模块 ==========
-- 基础配置模块用于管理系统字典和系统配置，支持配置缓存、验证、加密等功能

-- 1. 字典管理（sort=20）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '字典管理', 'system:dict', 1, 'system/dict', 'system/dict/index', 'dict', 20, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @dict_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:dict' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '查询字典', 'system:dict:query', 2, 1, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '新增字典', 'system:dict:add', 2, 2, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '编辑字典', 'system:dict:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '删除字典', 'system:dict:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @dict_menu_id IS NOT NULL;

-- 2. 配置管理（sort=21）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '配置管理', 'system:config', 1, 'system/config', 'system/config/index', 'setting', 21, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @config_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:config' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '查询配置', 'system:config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '新增配置', 'system:config:add', 2, 2, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '编辑配置', 'system:config:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '删除配置', 'system:config:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @config_menu_id IS NOT NULL;
-- 注意：配置变更日志功能使用 system:config:query 权限，作为配置管理的子功能，不需要单独菜单

-- ========== 第七步：系统管理 - 高级配置模块 ==========
-- 高级配置模块用于管理缓存和翻译消息，提供系统性能优化和国际化支持

-- 1. 缓存管理（sort=30）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '缓存管理', 'system:cache', 1, 'system/cache', 'system/cache/index', 'Box', 30, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @cache_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:cache' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @cache_menu_id, '查询缓存', 'system:cache:query', 2, 1, 1, 0, 0, 1, 0 WHERE @cache_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @cache_menu_id, '删除缓存', 'system:cache:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @cache_menu_id IS NOT NULL;

-- 2. 翻译消息（sort=31）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '翻译消息', 'system:translate', 1, 'system/translate-message', 'system/translate-message/index', 'Document', 31, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @translate_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:translate' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '查询翻译消息', 'system:translate:query', 2, 1, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '新增翻译消息', 'system:translate:add', 2, 2, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '编辑翻译消息', 'system:translate:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @translate_menu_id, '删除翻译消息', 'system:translate:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @translate_menu_id IS NOT NULL;

-- ========== 第八步：系统管理 - 日志管理模块（创建父菜单） ==========
-- 日志管理统一页面，包含操作日志、访问日志、错误日志、登录日志、慢SQL日志、登录风险日志等
-- 通过Tab切换不同日志类型，使用对应的按钮权限控制访问

-- 创建日志管理父菜单（sort=40）- 指向统一的日志管理页面
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '日志管理', 'system:log', 1, 'logs', 'logs/index', 'Document', 40, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @log_parent_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log' AND deleted = 0 LIMIT 1);

-- 注意：以下日志子菜单改为按钮权限（type=2），不再作为独立菜单显示
-- 它们将作为统一日志管理页面的 tab 切换权限

-- 1. 操作日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询操作日志', 'system:log:operate:query', 2, 1, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '删除操作日志', 'system:log:operate:delete', 2, 2, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 2. 访问日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询访问日志', 'system:log:access:query', 2, 3, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '删除访问日志', 'system:log:access:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 3. 错误日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询错误日志', 'system:log:error:query', 2, 5, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '编辑错误日志', 'system:log:error:edit', 2, 6, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '删除错误日志', 'system:log:error:delete', 2, 7, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 4. 登录日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询登录日志', 'system:log:login:query', 2, 8, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '删除登录日志', 'system:log:login:delete', 2, 9, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 5. 慢SQL日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询慢SQL日志', 'system:slow-sql-log:query', 2, 10, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '删除慢SQL日志', 'system:slow-sql-log:delete', 2, 11, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 6. 登录风险日志按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_parent_menu_id, '查询登录风险日志', 'system:login-risk-log:query', 2, 12, 1, 0, 0, 1, 0 WHERE @log_parent_menu_id IS NOT NULL;

-- 注意：登录日志已统一，支持通过用户类型筛选区分后台管理员和H5用户，不再需要独立的H5登录日志权限

-- ========== 第九步：系统管理 - 风险监控模块（创建父菜单） ==========
-- 风险监控模块用于管理登录风险记录和风险配置，帮助识别和处理异常登录行为

-- 创建风险监控父菜单（sort=50）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '风险监控', 'system:risk', 1, NULL, NULL, 'Warning', 50, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @risk_parent_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:risk' AND deleted = 0 LIMIT 1);

-- 1. 登录风险记录（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @risk_parent_menu_id, '登录风险记录', 'system:login-risk', 1, 'logs/login-risk', 'logs/login-risk/index', 'Warning', 1, 1, 1, 0, 1, 0
WHERE @risk_parent_menu_id IS NOT NULL;

SET @login_risk_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:login-risk' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 system:risk-log 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '查询风险记录', 'system:risk-log:query', 2, 1, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '处理风险记录', 'system:risk-log:handle', 2, 2, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_menu_id, '删除风险记录', 'system:risk-log:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @login_risk_menu_id IS NOT NULL;

-- 2. 登录风险配置（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @risk_parent_menu_id, '登录风险配置', 'system:login-risk-config', 1, 'system/login-risk-config', 'system/login-risk-config/index', 'Setting', 2, 1, 1, 0, 1, 0
WHERE @risk_parent_menu_id IS NOT NULL;

SET @login_risk_config_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:login-risk-config' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 system:risk-config 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '查询风险配置', 'system:risk-config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '新增风险配置', 'system:risk-config:create', 2, 2, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '更新风险配置', 'system:risk-config:update', 2, 3, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @login_risk_config_menu_id, '删除风险配置', 'system:risk-config:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @login_risk_config_menu_id IS NOT NULL;

-- ========== 第十步：系统管理 - 安全策略模块（创建父菜单） ==========
-- 安全策略模块用于管理用户IP登录限制和2FA（双因素认证）配置

-- 创建安全策略父菜单（sort=60）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '安全策略', 'system:security', 1, NULL, NULL, 'Lock', 60, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL;

SET @security_parent_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:security' AND deleted = 0 LIMIT 1);

-- 1. 用户IP登录限制（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @security_parent_menu_id, '用户IP登录限制', 'system:ip-limit', 1, 'system/user-ip-limit', 'system/user-ip-limit/index', 'Lock', 1, 1, 1, 0, 1, 0
WHERE @security_parent_menu_id IS NOT NULL;

SET @ip_limit_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:ip-limit' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '查询IP限制', 'system:ip-limit:query', 2, 1, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '新增IP限制', 'system:ip-limit:create', 2, 2, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '更新IP限制', 'system:ip-limit:update', 2, 3, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @ip_limit_menu_id, '删除IP限制', 'system:ip-limit:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @ip_limit_menu_id IS NOT NULL;

-- 2. 2FA管理（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @security_parent_menu_id, '2FA管理', 'system:2fa', 1, 'system/user-2fa', 'system/user-2fa/index', 'Key', 2, 1, 1, 0, 1, 0
WHERE @security_parent_menu_id IS NOT NULL;

SET @2fa_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:2fa' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @2fa_menu_id, '管理2FA', 'system:2fa:manage', 2, 1, 1, 0, 0, 1, 0 WHERE @2fa_menu_id IS NOT NULL;

-- ========== 第十一步：H5管理模块 ==========
-- H5管理模块用于管理H5用户、用户详情和H5页面显示配置

-- 1. H5用户管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5用户管理', 'h5:user', 1, 'h5/user', 'h5/user/index', 'user', 1, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL;

SET @h5_user_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '查询H5用户', 'h5:user:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '新增H5用户', 'h5:user:add', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '编辑H5用户', 'h5:user:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '删除H5用户', 'h5:user:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @h5_user_menu_id IS NOT NULL;

-- 2. H5用户详情管理（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5用户详情管理', 'h5:user-profile', 1, 'h5/user-profile', 'h5/user-profile/index', 'Document', 2, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL;

SET @h5_user_profile_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user-profile' AND deleted = 0 LIMIT 1);
-- 注意：H5用户详情页面使用独立的权限代码，但前端可以同时检查 h5:user 权限代码以保持兼容
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '查询用户详情', 'h5:user-profile:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '新增用户详情', 'h5:user-profile:add', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '编辑用户详情', 'h5:user-profile:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_profile_menu_id, '删除用户详情', 'h5:user-profile:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @h5_user_profile_menu_id IS NOT NULL;

-- 注意：H5登录日志已合并到系统管理的"日志管理"->"登录日志"中，通过用户类型筛选区分
-- 不再需要独立的H5登录日志菜单

-- 3. H5页面配置（sort=3）
-- 用于配置H5页面的Logo、Banner、金刚区、Tab、个人中心、系统设置菜单等显示配置
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5页面配置', 'h5:config', 1, 'h5/display-config', 'h5/display-config/index', 'setting', 3, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL;

SET @h5_config_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:config' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_config_menu_id, '查询H5配置', 'h5:config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @h5_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_config_menu_id, '编辑H5配置', 'h5:config:edit', 2, 2, 1, 0, 0, 1, 0 WHERE @h5_config_menu_id IS NOT NULL;

-- ========== 第十二步：代理管理模块 ==========
-- 代理管理模块用于管理代理信息和用户代理关系

-- 1. 代理管理（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '代理管理', 'agent:list', 1, 'agent/list', 'agent/index', 'connection', 1, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL;

SET @agent_list_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:list' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 agent:query, agent:add, agent:edit, agent:delete 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '查询代理', 'agent:query', 2, 1, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '新增代理', 'agent:add', 2, 2, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '编辑代理', 'agent:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '删除代理', 'agent:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @agent_list_menu_id IS NOT NULL;

-- 2. 用户代理关系（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '用户代理关系', 'agent:user-agent', 1, 'agent/user-agent', 'userAgent/index', 'link', 2, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL;

SET @user_agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:user-agent' AND deleted = 0 LIMIT 1);
-- 注意：前端使用 user-agent:query, user-agent:add, user-agent:delete 权限代码
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '查询用户代理关系', 'user-agent:query', 2, 1, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '新增用户代理关系', 'user-agent:add', 2, 2, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '删除用户代理关系', 'user-agent:delete', 2, 3, 1, 0, 0, 1, 0 WHERE @user_agent_menu_id IS NOT NULL;

-- ========== 第十三步：资金管理模块 ==========
-- 资金管理模块用于管理资金类型、用户账户、充值提现申请、汇率、资金操作和记录等

-- 1. 资金管理（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, '资金管理', 'fund', 1, '/fund', 'Layout', 'money', 4, 1, 1, 0, 1, 0);

SET @fund_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund' LIMIT 1);

-- 1.1 资金类型配置（sort=1）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '资金类型配置', 'fund:type-config', 1, 'fund/type-config', 'fund/type-config/index', 'setting', 1, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_type_config_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:type-config' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_type_config_menu_id, '查询资金类型', 'fund:type-config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_type_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_type_config_menu_id, '新增资金类型', 'fund:type-config:add', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_type_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_type_config_menu_id, '编辑资金类型', 'fund:type-config:edit', 2, 3, 1, 0, 0, 1, 0 WHERE @fund_type_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_type_config_menu_id, '删除资金类型', 'fund:type-config:delete', 2, 4, 1, 0, 0, 1, 0 WHERE @fund_type_config_menu_id IS NOT NULL;

-- 1.2 用户资金账户（sort=2）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '用户资金账户', 'fund:account', 1, 'fund/account', 'fund/account/index', 'wallet', 2, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_account_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:account' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_account_menu_id, '查询账户', 'fund:account:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_account_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_account_menu_id, '赠送资金', 'fund:account:gift', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_account_menu_id IS NOT NULL;

-- 1.3 充值申请（sort=3）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '充值申请', 'fund:recharge', 1, 'fund/recharge-apply', 'fund/recharge-apply/index', 'credit-card', 3, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_recharge_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:recharge' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_recharge_menu_id, '查询充值申请', 'fund:recharge:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_recharge_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_recharge_menu_id, '审核充值申请', 'fund:recharge:audit', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_recharge_menu_id IS NOT NULL;

-- 1.4 提现申请（sort=4）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '提现申请', 'fund:withdraw', 1, 'fund/withdraw-apply', 'fund/withdraw-apply/index', 'money', 4, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_withdraw_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:withdraw' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_withdraw_menu_id, '查询提现申请', 'fund:withdraw:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_withdraw_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_withdraw_menu_id, '审核提现申请', 'fund:withdraw:audit', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_withdraw_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_withdraw_menu_id, '完成提现', 'fund:withdraw:complete', 2, 3, 1, 0, 0, 1, 0 WHERE @fund_withdraw_menu_id IS NOT NULL;

-- 1.5 资金划转申请（sort=5）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '资金划转申请', 'fund:transfer', 1, 'fund/transfer-apply', 'fund/transfer-apply/index', 'switch', 5, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_transfer_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:transfer' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_transfer_menu_id, '查询划转申请', 'fund:transfer:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_transfer_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_transfer_menu_id, '审核划转申请', 'fund:transfer:audit', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_transfer_menu_id IS NOT NULL;

-- 1.6 汇率管理（sort=6）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '汇率管理', 'fund:exchange-rate', 1, 'fund/exchange-rate', 'fund/exchange-rate/index', 'trend-charts', 6, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_exchange_rate_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:exchange-rate' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_exchange_rate_menu_id, '查询汇率', 'fund:exchange-rate:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_exchange_rate_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_exchange_rate_menu_id, '编辑汇率', 'fund:exchange-rate:edit', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_exchange_rate_menu_id IS NOT NULL;

-- 1.7 资金操作（sort=7）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '资金操作', 'fund:operation', 1, 'fund/operation', 'fund/operation/index', 'operation', 7, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_operation_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:operation' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '执行资金操作', 'fund:operation:execute', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '批量执行操作', 'fund:operation:batch', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '冻结资金', 'fund:operation:freeze', 2, 3, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '解冻资金', 'fund:operation:unfreeze', 2, 4, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '消费资金', 'fund:operation:consume', 2, 5, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_operation_menu_id, '赠送资金', 'fund:operation:gift', 2, 6, 1, 0, 0, 1, 0 WHERE @fund_operation_menu_id IS NOT NULL;

-- 1.8 资金记录（sort=8）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '资金记录', 'fund:record', 1, 'fund/record', 'fund/record/index', 'documentation', 8, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_record_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:record' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_record_menu_id, '查询资金记录', 'fund:record:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_record_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_record_menu_id, '导出资金记录', 'fund:record:export', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_record_menu_id IS NOT NULL;

-- 1.9 资金配置管理（sort=9）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_menu_id, '资金配置管理', 'fund:config', 1, 'fund/config', 'fund/config/index', 'setting', 9, 1, 1, 0, 1, 0
WHERE @fund_menu_id IS NOT NULL;

SET @fund_config_menu_id = (SELECT id FROM sys_permission WHERE code = 'fund:config' AND deleted = 0 LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_config_menu_id, '查询资金配置', 'fund:config:query', 2, 1, 1, 0, 0, 1, 0 WHERE @fund_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_config_menu_id, '编辑资金配置', 'fund:config:edit', 2, 2, 1, 0, 0, 1, 0 WHERE @fund_config_menu_id IS NOT NULL;
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @fund_config_menu_id, '管理全局配置', 'fund:config:global', 2, 3, 1, 0, 0, 1, 0 WHERE @fund_config_menu_id IS NOT NULL;

-- ========== 第十四步：确保超级管理员拥有所有权限 ==========
-- 将超级管理员角色（code='admin'）关联到所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.deleted = 0
ON DUPLICATE KEY UPDATE role_id = role_id;

-- ========== 完成提示 ==========
SELECT 
    '权限数据清空并重新插入完成！' AS message,
    (SELECT COUNT(*) FROM sys_permission WHERE deleted = 0) AS total_permissions,
    (SELECT COUNT(*) FROM sys_permission WHERE type = 1 AND deleted = 0) AS total_menus,
    (SELECT COUNT(*) FROM sys_permission WHERE type = 2 AND deleted = 0) AS total_buttons,
    (SELECT COUNT(*) FROM sys_role_permission WHERE role_id IN (SELECT id FROM sys_role WHERE code = 'admin')) AS admin_permissions;
