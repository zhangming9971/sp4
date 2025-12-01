-- ========== 数据库初始化脚本 ==========
-- 注意：此脚本会在应用启动时自动执行
-- 使用 CREATE TABLE IF NOT EXISTS 确保可以安全重复执行
-- 数据库连接信息请参考 application-dev.yml 或 application-prod.yml

-- ========== 租户管理表 ==========

-- 租户表
CREATE TABLE IF NOT EXISTS `sys_tenant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `tenant_name` VARCHAR(100) NOT NULL COMMENT '租户名称',
    `tenant_code` VARCHAR(50) NOT NULL COMMENT '租户编码（唯一）',
    `contact_name` VARCHAR(50) COMMENT '联系人姓名',
    `contact_phone` VARCHAR(20) COMMENT '联系人电话',
    `contact_email` VARCHAR(100) COMMENT '联系人邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `expire_time` DATETIME COMMENT '到期时间（null表示永久有效）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_code` (`tenant_code`),
    KEY `idx_status` (`status`),
    KEY `idx_expire_time` (`expire_time`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

-- 插入默认租户（系统租户）
INSERT INTO `sys_tenant` (`tenant_name`, `tenant_code`, `contact_name`, `contact_phone`, `contact_email`, `status`, `remark`, `version`, `deleted`) 
VALUES 
('系统租户', 'system', '系统管理员', '13800138000', 'admin@example.com', 1, '系统默认租户，不可删除', 0, 0)
ON DUPLICATE KEY UPDATE `tenant_code` = VALUES(`tenant_code`);

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入示例数据
INSERT INTO `user` (`username`, `password`, `email`, `phone`, `version`, `tenant_id`, `deleted`) VALUES
('admin', 'admin123', 'admin@example.com', '13800138000', 0, 1, 0),
('user1', 'user123', 'user1@example.com', '13800138001', 0, 1, 0),
('user2', 'user123', 'user2@example.com', '13800138002', 0, 1, 0)
ON DUPLICATE KEY UPDATE `username` = VALUES(`username`);

-- 创建慢 SQL 日志表（可选，如果 slow-sql.save-to-database 为 true 时需要）
CREATE TABLE IF NOT EXISTS `sys_slow_sql_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sql` TEXT NOT NULL COMMENT 'SQL 语句',
    `params` TEXT COMMENT 'SQL 参数（JSON 格式）',
    `execution_time` BIGINT NOT NULL COMMENT '执行时间（毫秒）',
    `slow_sql_threshold` BIGINT NOT NULL COMMENT '慢 SQL 阈值（毫秒）',
    `mapper_method` VARCHAR(500) COMMENT 'Mapper 方法全限定名',
    `execution_time_formatted` VARCHAR(50) COMMENT '执行时间（格式化）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_execution_time` (`execution_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='慢 SQL 日志表';

-- 创建翻译消息表
CREATE TABLE IF NOT EXISTS `sys_translate_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `error_code` INT NOT NULL COMMENT '错误码（关联 ErrorCode 枚举）',
    `message_key` VARCHAR(200) NOT NULL COMMENT '消息 key（用于国际化）',
    `source_text` TEXT NOT NULL COMMENT '源文本（通常是中文）',
    `source_language` VARCHAR(10) NOT NULL DEFAULT 'zh_CN' COMMENT '源语言代码',
    `target_language` VARCHAR(10) NOT NULL COMMENT '目标语言代码',
    `translated_text` TEXT NOT NULL COMMENT '翻译后的文本',
    `translation_provider` VARCHAR(50) COMMENT '翻译服务提供商（google, baidu等）',
    `is_auto_translated` TINYINT DEFAULT 0 COMMENT '是否自动翻译：0-手动，1-自动',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_error_code_lang` (`error_code`, `source_language`, `target_language`),
    UNIQUE KEY `uk_message_lang` (`message_key`, `source_language`, `target_language`),
    KEY `idx_error_code` (`error_code`),
    KEY `idx_message_key` (`message_key`),
    KEY `idx_target_language` (`target_language`),
    KEY `idx_source_language` (`source_language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='翻译消息表（根据错误码关联）';

-- 插入系统异常消息（翻译API失败时使用，错误码 503）
INSERT INTO `sys_translate_message` 
(`error_code`, `message_key`, `source_text`, `source_language`, `target_language`, `translated_text`, `is_auto_translated`) 
VALUES
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'zh_CN', '系统内部错误，请稍后重试', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'en_US', 'Internal system error, please try again later', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'en', 'Internal system error, please try again later', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ja_JP', 'システム内部エラー、後でもう一度お試しください', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ja', 'システム内部エラー、後でもう一度お試しください', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ko_KR', '시스템 내부 오류, 나중에 다시 시도해주세요', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ko', '시스템 내부 오류, 나중에 다시 시도해주세요', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'fr_FR', 'Erreur interne du système, veuillez réessayer plus tard', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'fr', 'Erreur interne du système, veuillez réessayer plus tard', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'de_DE', 'Interner Systemfehler, bitte versuchen Sie es später erneut', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'de', 'Interner Systemfehler, bitte versuchen Sie es später erneut', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'es_ES', 'Error interno del sistema, por favor intente más tarde', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'es', 'Error interno del sistema, por favor intente más tarde', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ru_RU', 'Внутренняя ошибка системы, пожалуйста, попробуйте позже', 0),
(503, 'error.503', '系统内部错误，请稍后重试', 'zh_CN', 'ru', 'Внутренняя ошибка системы, пожалуйста, попробуйте позже', 0)
ON DUPLICATE KEY UPDATE `translated_text` = VALUES(`translated_text`);

-- ========== RBAC 权限系统表 ==========

-- 部门表
CREATE TABLE IF NOT EXISTS `sys_dept` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父部门ID（0表示顶级部门）',
    `dept_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
    `dept_code` VARCHAR(50) COMMENT '部门编码（唯一）',
    `leader` VARCHAR(50) COMMENT '部门负责人',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dept_code` (`dept_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- 插入默认部门（系统部门）
INSERT INTO `sys_dept` (`dept_name`, `dept_code`, `parent_id`, `status`, `version`, `tenant_id`, `deleted`) 
VALUES 
('系统部门', 'system', 0, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `dept_code` = VALUES(`dept_code`);

-- 系统用户表（扩展原有用户表）
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `dept_id` BIGINT COMMENT '部门ID',
    `agent_id` BIGINT COMMENT '代理ID（可选，后台用户可绑定代理）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_agent_id` (`agent_id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    CONSTRAINT `fk_sys_user_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码（唯一）',
    `data_scope` TINYINT DEFAULT 0 COMMENT '数据权限范围：0-全部数据，1-本部门及下级部门，2-本部门，3-本人',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 为已存在的表添加字段（如果字段不存在）
-- 注意：这些ALTER TABLE语句在MySQL 8.0+中可以使用IF NOT EXISTS，但为了兼容性，使用存储过程
DELIMITER $$
CREATE PROCEDURE IF NOT EXISTS add_columns_if_not_exists()
BEGIN
    -- 为sys_user表添加dept_id和agent_id字段
    IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_SCHEMA = DATABASE() 
                   AND TABLE_NAME = 'sys_user' 
                   AND COLUMN_NAME = 'dept_id') THEN
        ALTER TABLE `sys_user` ADD COLUMN `dept_id` BIGINT COMMENT '部门ID' AFTER `phone`;
        ALTER TABLE `sys_user` ADD KEY `idx_dept_id` (`dept_id`);
    END IF;
    
    IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_SCHEMA = DATABASE() 
                   AND TABLE_NAME = 'sys_user' 
                   AND COLUMN_NAME = 'agent_id') THEN
        ALTER TABLE `sys_user` ADD COLUMN `agent_id` BIGINT COMMENT '代理ID（可选，后台用户可绑定代理）' AFTER `dept_id`;
        ALTER TABLE `sys_user` ADD KEY `idx_agent_id` (`agent_id`);
    END IF;
    
    -- 为sys_role表添加data_scope字段
    IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_SCHEMA = DATABASE() 
                   AND TABLE_NAME = 'sys_role' 
                   AND COLUMN_NAME = 'data_scope') THEN
        ALTER TABLE `sys_role` ADD COLUMN `data_scope` TINYINT DEFAULT 0 COMMENT '数据权限范围：0-全部数据，1-本部门及下级部门，2-本部门，3-本人' AFTER `code`;
    END IF;
END$$
DELIMITER ;

-- 执行存储过程添加字段
CALL add_columns_if_not_exists();

-- 删除存储过程
DROP PROCEDURE IF EXISTS add_columns_if_not_exists;

-- 权限表（菜单/按钮）
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID（0表示顶级）',
    `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `code` VARCHAR(100) NOT NULL COMMENT '权限编码（唯一）',
    `type` TINYINT NOT NULL COMMENT '类型：1-菜单，2-按钮',
    `path` VARCHAR(200) COMMENT '路由路径（菜单）',
    `component` VARCHAR(200) COMMENT '组件路径（菜单）',
    `icon` VARCHAR(100) COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见：0-隐藏，1-显示',
    `keep_alive` TINYINT DEFAULT 0 COMMENT '是否缓存：0-不缓存，1-缓存',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表（菜单/按钮）';

-- 用户角色关联表（关联表，不需要多租户字段）
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表（关联表，不需要多租户字段）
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

-- 插入初始数据
-- 注意：系统管理员用户由 InitDataRunner 自动创建（密码会自动加密）
-- 默认用户名：admin，默认密码：admin123
-- 如果需要手动插入，密码需要使用 BCrypt 加密

-- 2. 插入默认角色
INSERT INTO `sys_role` (`name`, `code`, `sort`, `status`, `version`, `tenant_id`, `deleted`) 
VALUES 
('超级管理员', 'admin', 1, 1, 0, 1, 0),
('普通用户', 'user', 2, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 3. 插入默认权限（菜单）
-- 先插入系统管理父菜单
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, '系统管理', 'system', 1, '/system', 'Layout', 'system', 1, 1, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 获取系统管理菜单的ID，然后插入子菜单
SET @system_menu_id = (SELECT id FROM sys_permission WHERE code = 'system' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '用户管理', 'system:user', 1, 'system/user', 'system/user/index', 'user', 2, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '角色管理', 'system:role', 1, 'system/role', 'system/role/index', 'peoples', 3, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '权限管理', 'system:permission', 1, 'system/permission', 'system/permission/index', 'lock', 4, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 4. 插入默认权限（按钮）- 注意：这里使用子查询可能会有问题，实际使用时建议分步执行
-- 先获取用户管理菜单的ID，然后插入按钮权限
SET @user_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:user' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '新增用户', 'system:user:add', 2, 1, 1, 0, 0, 1, 0
WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '编辑用户', 'system:user:edit', 2, 2, 1, 0, 0, 1, 0
WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '删除用户', 'system:user:delete', 2, 3, 1, 0, 0, 1, 0
WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_menu_id, '查询用户', 'system:user:query', 2, 4, 1, 0, 0, 1, 0
WHERE @user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入角色管理按钮权限
SET @role_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:role' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '查询角色', 'system:role:query', 2, 1, 1, 0, 0, 1, 0
WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '新增角色', 'system:role:add', 2, 2, 1, 0, 0, 1, 0
WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '编辑角色', 'system:role:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @role_menu_id, '删除角色', 'system:role:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @role_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入权限管理按钮权限
SET @permission_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:permission' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '查询权限', 'system:permission:query', 2, 1, 1, 0, 0, 1, 0
WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '新增权限', 'system:permission:add', 2, 2, 1, 0, 0, 1, 0
WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '编辑权限', 'system:permission:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @permission_menu_id, '删除权限', 'system:permission:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @permission_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 5. 关联用户和角色（admin 用户 -> 超级管理员角色）
INSERT INTO `sys_user_role` (`user_id`, `role_id`) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'admin' AND r.code = 'admin'
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`);

-- 6. 关联角色和权限（超级管理员拥有所有权限）
-- 注意：只关联未删除的权限（deleted = 0）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.deleted = 0
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- ========== 字典管理表 ==========

-- 系统字典类型表
CREATE TABLE IF NOT EXISTS `sys_dict` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `name` VARCHAR(50) NOT NULL COMMENT '字典名称',
    `code` VARCHAR(50) NOT NULL COMMENT '字典编码（唯一）',
    `description` VARCHAR(500) COMMENT '字典描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统字典类型表';

-- 系统字典项表
CREATE TABLE IF NOT EXISTS `sys_dict_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `dict_id` BIGINT NOT NULL COMMENT '字典类型ID',
    `dict_code` VARCHAR(50) NOT NULL COMMENT '字典编码（关联字典类型的code）',
    `label` VARCHAR(100) NOT NULL COMMENT '字典项标签（显示文本）',
    `value` VARCHAR(100) NOT NULL COMMENT '字典项值',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `color` VARCHAR(50) COMMENT '颜色（用于前端显示，如：success, warning, danger等）',
    `css_class` VARCHAR(100) COMMENT 'CSS类名（用于前端显示）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dict_id` (`dict_id`),
    KEY `idx_dict_code` (`dict_code`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    UNIQUE KEY `uk_dict_code_value` (`dict_code`, `value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统字典项表';

-- 插入示例字典数据
INSERT INTO `sys_dict` (`name`, `code`, `description`, `sort`, `status`, `version`, `tenant_id`, `deleted`) 
VALUES 
('用户状态', 'user_status', '用户状态字典', 1, 1, 0, 1, 0),
('性别', 'gender', '性别字典', 2, 1, 0, 1, 0),
('是否', 'yes_no', '是否字典', 3, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入示例字典项数据
INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `color`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'user_status', '启用', '1', 1, 1, 'success', 0, 1, 0 FROM sys_dict d WHERE d.code = 'user_status'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);
INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `color`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'user_status', '禁用', '0', 2, 1, 'danger', 0, 1, 0 FROM sys_dict d WHERE d.code = 'user_status'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);

INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'gender', '男', '1', 1, 1, 0, 1, 0 FROM sys_dict d WHERE d.code = 'gender'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);
INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'gender', '女', '2', 2, 1, 0, 1, 0 FROM sys_dict d WHERE d.code = 'gender'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);

INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `color`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'yes_no', '是', '1', 1, 1, 'success', 0, 1, 0 FROM sys_dict d WHERE d.code = 'yes_no'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);
INSERT INTO `sys_dict_item` (`dict_id`, `dict_code`, `label`, `value`, `sort`, `status`, `color`, `version`, `tenant_id`, `deleted`) 
SELECT d.id, 'yes_no', '否', '0', 2, 1, 'info', 0, 1, 0 FROM sys_dict d WHERE d.code = 'yes_no'
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);

-- ========== 配置管理表 ==========

-- 系统配置表
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键（唯一）',
    `config_value` TEXT COMMENT '配置值',
    `config_type` TINYINT DEFAULT 1 COMMENT '配置类型：1-字符串，2-数字，3-布尔值，4-JSON',
    `config_group` VARCHAR(50) COMMENT '配置分组',
    `is_system` TINYINT DEFAULT 0 COMMENT '是否系统配置：0-否，1-是（系统配置不可删除）',
    `is_encrypted` TINYINT DEFAULT 0 COMMENT '是否加密：0-否，1-是',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_config_group` (`config_group`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 插入示例配置数据
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`) 
VALUES 
('系统名称', 'system.name', 'SpringBoot4管理系统', 1, 'system', 1, 0, 1, 1, 0, 1, 0),
('系统版本', 'system.version', '1.0.0', 1, 'system', 1, 0, 2, 1, 0, 1, 0),
('系统描述', 'system.description', '基于SpringBoot4的后台管理系统', 1, 'system', 1, 0, 3, 1, 0, 1, 0),
('文件上传大小限制(MB)', 'upload.maxSize', '10', 2, 'upload', 0, 0, 1, 1, 0, 1, 0),
('文件上传类型', 'upload.allowedTypes', 'jpg,jpeg,png,gif,pdf,doc,docx', 1, 'upload', 0, 0, 2, 1, 0, 1, 0),
('是否启用验证码', 'captcha.enabled', 'true', 3, 'captcha', 0, 0, 1, 1, 0, 1, 0),
('验证码类型', 'captcha.type', 'math', 1, 'captcha', 0, 0, 2, 1, 0, 1, 0),
('JWT过期时间(小时)', 'jwt.expireHours', '24', 2, 'jwt', 1, 0, 1, 1, 0, 1, 0),
('JWT刷新时间(小时)', 'jwt.refreshHours', '168', 2, 'jwt', 1, 0, 2, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `config_key` = VALUES(`config_key`);

-- 插入字典管理和配置管理的权限
SET @system_menu_id = (SELECT id FROM sys_permission WHERE code = 'system' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '字典管理', 'system:dict', 1, 'system/dict', 'system/dict/index', 'dict', 5, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '配置管理', 'system:config', 1, 'system/config', 'system/config/index', 'setting', 6, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入字典管理按钮权限
SET @dict_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:dict' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '查询字典', 'system:dict:query', 2, 1, 1, 0, 0, 1, 0
WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '新增字典', 'system:dict:add', 2, 2, 1, 0, 0, 1, 0
WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '编辑字典', 'system:dict:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @dict_menu_id, '删除字典', 'system:dict:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @dict_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入配置管理按钮权限
SET @config_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:config' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '查询配置', 'system:config:query', 2, 1, 1, 0, 0, 1, 0
WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '新增配置', 'system:config:add', 2, 2, 1, 0, 0, 1, 0
WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '编辑配置', 'system:config:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @config_menu_id, '删除配置', 'system:config:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @config_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 关联超级管理员角色和新增权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.code LIKE 'system:dict%'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.code LIKE 'system:config%'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- ========== 日志管理表 ==========

-- 系统操作日志表
CREATE TABLE IF NOT EXISTS `sys_operate_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `module` VARCHAR(50) COMMENT '操作模块',
    `operate_type` VARCHAR(20) COMMENT '操作类型（CREATE, UPDATE, DELETE, QUERY, EXPORT, IMPORT等）',
    `content` VARCHAR(500) COMMENT '操作内容',
    `method` VARCHAR(10) COMMENT '请求方法（GET, POST, PUT, DELETE等）',
    `url` VARCHAR(500) COMMENT '请求URL',
    `params` TEXT COMMENT '请求参数（JSON格式）',
    `result` TEXT COMMENT '返回结果（JSON格式）',
    `execution_time` BIGINT COMMENT '执行时间（毫秒）',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `status` TINYINT DEFAULT 1 COMMENT '操作状态：0-失败，1-成功',
    `error_msg` TEXT COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_operate_type` (`operate_type`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

-- 系统访问日志表
CREATE TABLE IF NOT EXISTS `sys_access_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID（未登录时为null）',
    `username` VARCHAR(50) COMMENT '用户名（未登录时为null）',
    `method` VARCHAR(10) COMMENT '请求方法（GET, POST, PUT, DELETE等）',
    `url` VARCHAR(500) COMMENT '请求URL',
    `params` TEXT COMMENT '请求参数',
    `status_code` INT COMMENT '响应状态码',
    `execution_time` BIGINT COMMENT '执行时间（毫秒）',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `referer` VARCHAR(500) COMMENT '请求来源',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_method` (`method`),
    KEY `idx_status_code` (`status_code`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统访问日志表';

-- 系统错误日志表
CREATE TABLE IF NOT EXISTS `sys_error_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID（未登录时为null）',
    `username` VARCHAR(50) COMMENT '用户名（未登录时为null）',
    `error_type` VARCHAR(50) COMMENT '错误类型（EXCEPTION, ERROR, WARNING等）',
    `error_message` TEXT COMMENT '错误消息',
    `error_stack` TEXT COMMENT '错误堆栈',
    `method` VARCHAR(10) COMMENT '请求方法（GET, POST, PUT, DELETE等）',
    `url` VARCHAR(500) COMMENT '请求URL',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `handle_status` TINYINT DEFAULT 0 COMMENT '处理状态：0-未处理，1-已处理',
    `handler` VARCHAR(50) COMMENT '处理人',
    `handle_time` DATETIME COMMENT '处理时间',
    `handle_remark` VARCHAR(500) COMMENT '处理备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_error_type` (`error_type`),
    KEY `idx_handle_status` (`handle_status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统错误日志表';

-- 插入日志管理权限
SET @system_menu_id = (SELECT id FROM sys_permission WHERE code = 'system' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @system_menu_id, '日志管理', 'system:log', 1, 'system/log', 'system/log/index', 'document', 7, 1, 1, 0, 1, 0
WHERE @system_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入日志管理按钮权限
SET @log_menu_id = (SELECT id FROM sys_permission WHERE code = 'system:log' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '查询日志', 'system:log:query', 2, 1, 1, 0, 0, 1, 0
WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '编辑日志', 'system:log:edit', 2, 2, 1, 0, 0, 1, 0
WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @log_menu_id, '删除日志', 'system:log:delete', 2, 3, 1, 0, 0, 1, 0
WHERE @log_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 关联超级管理员角色和日志管理权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.code LIKE 'system:log%'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- 插入 H5 管理菜单（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, 'H5管理', 'h5', 1, '/h5', 'Layout', 'user', 10, 1, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 获取 H5 管理菜单的ID，然后插入子菜单
SET @h5_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_menu_id, 'H5用户管理', 'h5:user', 1, 'h5/user', 'h5/user/index', 'user', 1, 1, 1, 0, 1, 0
WHERE @h5_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入 H5 用户管理按钮权限
SET @h5_user_menu_id = (SELECT id FROM sys_permission WHERE code = 'h5:user' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '查询H5用户', 'h5:user:query', 2, 1, 1, 0, 0, 1, 0
WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '新增H5用户', 'h5:user:add', 2, 2, 1, 0, 0, 1, 0
WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '编辑H5用户', 'h5:user:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @h5_user_menu_id, '删除H5用户', 'h5:user:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @h5_user_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入代理管理菜单（顶级菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
VALUES 
(0, '代理管理', 'agent', 1, '/agent', 'Layout', 'connection', 11, 1, 1, 0, 1, 0)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 获取代理管理菜单的ID，然后插入子菜单
SET @agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '代理管理', 'agent:list', 1, 'agent/list', 'agent/index', 'connection', 1, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_menu_id, '用户代理关系', 'agent:user-agent', 1, 'agent/user-agent', 'userAgent/index', 'link', 2, 1, 1, 0, 1, 0
WHERE @agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入代理管理按钮权限（使用与前端一致的权限代码）
SET @agent_list_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:list' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '查询代理', 'agent:query', 2, 1, 1, 0, 0, 1, 0
WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '新增代理', 'agent:add', 2, 2, 1, 0, 0, 1, 0
WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '编辑代理', 'agent:edit', 2, 3, 1, 0, 0, 1, 0
WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @agent_list_menu_id, '删除代理', 'agent:delete', 2, 4, 1, 0, 0, 1, 0
WHERE @agent_list_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入用户代理关系按钮权限（使用与前端一致的权限代码）
SET @user_agent_menu_id = (SELECT id FROM sys_permission WHERE code = 'agent:user-agent' LIMIT 1);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '查询用户代理关系', 'user-agent:query', 2, 1, 1, 0, 0, 1, 0
WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '新增用户代理关系', 'user-agent:add', 2, 2, 1, 0, 0, 1, 0
WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`, `visible`, `version`, `tenant_id`, `deleted`) 
SELECT @user_agent_menu_id, '删除用户代理关系', 'user-agent:delete', 2, 3, 1, 0, 0, 1, 0
WHERE @user_agent_menu_id IS NOT NULL
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 关联超级管理员角色和 H5 管理、代理管理权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.code LIKE 'h5%'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.code LIKE 'agent%'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- ========== H5用户表 ==========

-- H5用户表（主表，存储基础信息）
CREATE TABLE IF NOT EXISTS `h5_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名（唯一）',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `email` VARCHAR(100) COMMENT '邮箱（唯一，可为空）',
    `phone` VARCHAR(20) COMMENT '手机号（唯一，可为空）',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `birthday` DATE COMMENT '生日',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `register_ip` VARCHAR(50) COMMENT '注册IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='H5用户表（主表）';

-- H5用户详情表（扩展表，存储用户详细信息）
CREATE TABLE IF NOT EXISTS `h5_user_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（关联h5_user表）',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `id_card` VARCHAR(18) COMMENT '身份证号',
    `id_card_verified` TINYINT DEFAULT 0 COMMENT '实名认证状态：0-未认证，1-已认证',
    `email_verified` TINYINT DEFAULT 0 COMMENT '邮箱验证状态：0-未验证，1-已验证',
    `phone_verified` TINYINT DEFAULT 0 COMMENT '手机验证状态：0-未验证，1-已验证',
    `country` VARCHAR(50) COMMENT '国家',
    `province` VARCHAR(50) COMMENT '省份',
    `city` VARCHAR(50) COMMENT '城市',
    `district` VARCHAR(50) COMMENT '区县',
    `address` VARCHAR(255) COMMENT '详细地址',
    `zip_code` VARCHAR(10) COMMENT '邮政编码',
    `occupation` VARCHAR(50) COMMENT '职业',
    `company` VARCHAR(100) COMMENT '公司/单位',
    `education` TINYINT DEFAULT 0 COMMENT '学历：0-未知，1-小学，2-初中，3-高中，4-大专，5-本科，6-硕士，7-博士',
    `bio` TEXT COMMENT '个人简介',
    `interests` TEXT COMMENT '兴趣爱好（JSON格式）',
    `emergency_contact_name` VARCHAR(50) COMMENT '紧急联系人姓名',
    `emergency_contact_phone` VARCHAR(20) COMMENT '紧急联系人电话',
    `emergency_contact_relation` VARCHAR(20) COMMENT '紧急联系人关系',
    `user_level` TINYINT DEFAULT 0 COMMENT '用户等级：0-普通用户，1-VIP，2-SVIP，3-超级VIP',
    `points` BIGINT DEFAULT 0 COMMENT '用户积分',
    `member_level` VARCHAR(20) COMMENT '会员等级',
    `member_expire_time` DATETIME COMMENT '会员到期时间',
    `agent_id` BIGINT COMMENT '代理ID（关联agent表）',
    `agent_name` VARCHAR(100) COMMENT '代理名称（冗余字段）',
    `agent_code` VARCHAR(50) COMMENT '代理编码（冗余字段）',
    `inviter_id` BIGINT COMMENT '邀请人ID',
    `invite_code` VARCHAR(20) COMMENT '邀请码',
    `my_invite_code` VARCHAR(20) COMMENT '我的邀请码',
    `source` TINYINT DEFAULT 0 COMMENT '用户来源：0-直接注册，1-邀请注册，2-第三方登录',
    `third_party_type` VARCHAR(20) COMMENT '第三方登录类型：wechat, qq, alipay等',
    `third_party_id` VARCHAR(100) COMMENT '第三方登录ID',
    `register_source` VARCHAR(20) COMMENT '注册来源：web, app, h5, wechat等',
    `device_type` VARCHAR(20) COMMENT '设备类型：pc, mobile, tablet等',
    `device_id` VARCHAR(100) COMMENT '设备ID',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_id_card` (`id_card`),
    UNIQUE KEY `uk_my_invite_code` (`my_invite_code`),
    KEY `idx_user_level` (`user_level`),
    KEY `idx_member_level` (`member_level`),
    KEY `idx_inviter_id` (`inviter_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    CONSTRAINT `fk_h5_user_profile_user` FOREIGN KEY (`user_id`) REFERENCES `h5_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='H5用户详情表（扩展表）';

-- 代理表
CREATE TABLE IF NOT EXISTS `agent` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `agent_name` VARCHAR(100) NOT NULL COMMENT '代理名称',
    `agent_code` VARCHAR(50) NOT NULL COMMENT '代理编码（唯一）',
    `sys_user_id` BIGINT COMMENT '关联的后台用户ID（SysUser的ID）',
    `sys_username` VARCHAR(50) COMMENT '关联的后台用户名（冗余字段）',
    `invite_code` VARCHAR(50) NOT NULL COMMENT '代理邀请码（唯一，用于H5用户绑定）',
    `agent_level` INT DEFAULT 1 COMMENT '代理等级：1-一级代理，2-二级代理，3-三级代理...',
    `parent_agent_id` BIGINT COMMENT '上级代理ID（如果存在多级代理）',
    `contact_name` VARCHAR(50) COMMENT '联系人姓名',
    `contact_phone` VARCHAR(20) COMMENT '联系人电话',
    `contact_email` VARCHAR(100) COMMENT '联系人邮箱',
    `region` VARCHAR(100) COMMENT '代理区域',
    `agent_type` TINYINT DEFAULT 1 COMMENT '代理类型：1-个人代理，2-企业代理',
    `company_name` VARCHAR(200) COMMENT '企业名称（企业代理时使用）',
    `credit_code` VARCHAR(50) COMMENT '统一社会信用代码（企业代理时使用）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_agent_code` (`agent_code`),
    UNIQUE KEY `uk_invite_code` (`invite_code`),
    UNIQUE KEY `uk_sys_user_id` (`sys_user_id`),
    KEY `idx_agent_level` (`agent_level`),
    KEY `idx_parent_agent_id` (`parent_agent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_agent_type` (`agent_type`),
    KEY `idx_region` (`region`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    CONSTRAINT `fk_agent_sys_user` FOREIGN KEY (`sys_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理表';

-- 用户代理关系表
CREATE TABLE IF NOT EXISTS `user_agent` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `agent_id` BIGINT NOT NULL COMMENT '代理ID（关联agent表）',
    `agent_name` VARCHAR(100) COMMENT '代理名称（冗余字段，便于查询）',
    `agent_code` VARCHAR(50) COMMENT '代理编码（冗余字段，便于查询）',
    `user_id` BIGINT NOT NULL COMMENT '被代理用户ID（H5用户ID）',
    `username` VARCHAR(50) COMMENT '被代理用户名（冗余字段，便于查询）',
    `agent_level` INT DEFAULT 1 COMMENT '代理层级：1-一级代理，2-二级代理，3-三级代理...',
    `parent_agent_id` BIGINT COMMENT '上级代理ID（如果存在多级代理）',
    `invite_code` VARCHAR(50) COMMENT '邀请码（用于建立代理关系）',
    `status` TINYINT DEFAULT 1 COMMENT '代理关系状态：0-已解除，1-正常',
    `bind_time` DATETIME COMMENT '绑定时间',
    `unbind_time` DATETIME COMMENT '解除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`, `status`),
    KEY `idx_agent_id` (`agent_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_agent_level` (`agent_level`),
    KEY `idx_parent_agent_id` (`parent_agent_id`),
    KEY `idx_invite_code` (`invite_code`),
    KEY `idx_status` (`status`),
    KEY `idx_bind_time` (`bind_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    CONSTRAINT `fk_user_agent_agent` FOREIGN KEY (`agent_id`) REFERENCES `agent` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_user_agent_user` FOREIGN KEY (`user_id`) REFERENCES `h5_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户代理关系表';

-- H5用户登录日志表
CREATE TABLE IF NOT EXISTS `h5_user_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID（登录失败时为null）',
    `username` VARCHAR(50) COMMENT '用户名（登录失败时为null）',
    `account` VARCHAR(100) COMMENT '登录账号（可能是用户名、邮箱或手机号）',
    `login_type` VARCHAR(20) COMMENT '登录方式：username-用户名，email-邮箱，phone-手机号',
    `login_ip` VARCHAR(50) COMMENT '登录IP',
    `login_location` VARCHAR(200) COMMENT '登录地点（根据IP解析）',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `device_type` VARCHAR(20) COMMENT '设备类型：pc, mobile, tablet等',
    `browser` VARCHAR(50) COMMENT '浏览器类型',
    `os` VARCHAR(50) COMMENT '操作系统',
    `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败，1-成功',
    `failure_reason` VARCHAR(200) COMMENT '失败原因（登录失败时记录）',
    `login_time` DATETIME COMMENT '登录时间',
    `logout_time` DATETIME COMMENT '登出时间',
    `session_duration` BIGINT COMMENT '会话时长（秒）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_account` (`account`),
    KEY `idx_login_type` (`login_type`),
    KEY `idx_login_ip` (`login_ip`),
    KEY `idx_status` (`status`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    CONSTRAINT `fk_h5_user_login_log_user` FOREIGN KEY (`user_id`) REFERENCES `h5_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='H5用户登录日志表';

-- 创建系统用户（后台管理员）登录日志表
CREATE TABLE IF NOT EXISTS `sys_user_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID（登录失败时为null）',
    `username` VARCHAR(50) COMMENT '用户名（登录失败时为null）',
    `account` VARCHAR(100) COMMENT '登录账号（用户名）',
    `login_ip` VARCHAR(50) COMMENT '登录IP',
    `login_location` VARCHAR(200) COMMENT '登录地点（根据IP解析）',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `device_type` VARCHAR(20) COMMENT '设备类型：pc, mobile, tablet等',
    `browser` VARCHAR(50) COMMENT '浏览器类型',
    `os` VARCHAR(50) COMMENT '操作系统',
    `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败，1-成功',
    `failure_reason` VARCHAR(200) COMMENT '失败原因（登录失败时记录）',
    `risk_level` TINYINT DEFAULT 0 COMMENT '风险等级：0-正常，1-低风险，2-中风险，3-高风险',
    `risk_reason` VARCHAR(500) COMMENT '风险原因（多个原因用逗号分隔）',
    `login_time` DATETIME COMMENT '登录时间',
    `logout_time` DATETIME COMMENT '登出时间',
    `session_duration` BIGINT COMMENT '会话时长（秒）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_account` (`account`),
    KEY `idx_login_ip` (`login_ip`),
    KEY `idx_status` (`status`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户（后台管理员）登录日志表';

-- 创建登录风险记录表
CREATE TABLE IF NOT EXISTS `sys_login_risk_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `user_type` VARCHAR(20) COMMENT '用户类型：admin-后台管理员，h5-H5用户',
    `risk_type` VARCHAR(50) COMMENT '风险类型：failed_count-频繁失败，ip_anomaly-IP异常，location_anomaly-异地登录，device_anomaly-设备异常',
    `risk_level` TINYINT COMMENT '风险等级：1-低风险，2-中风险，3-高风险',
    `risk_detail` TEXT COMMENT '风险详情（JSON格式，包含具体检测结果）',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `location` VARCHAR(200) COMMENT '地理位置',
    `device_info` TEXT COMMENT '设备信息（JSON格式）',
    `handle_status` TINYINT DEFAULT 0 COMMENT '处理状态：0-未处理，1-已处理',
    `handle_remark` VARCHAR(500) COMMENT '处理备注',
    `handler` VARCHAR(50) COMMENT '处理人',
    `handle_time` DATETIME COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_user_type` (`user_type`),
    KEY `idx_risk_type` (`risk_type`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_handle_status` (`handle_status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录风险记录表';

-- 创建登录风险配置表
CREATE TABLE IF NOT EXISTS `sys_login_risk_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键（唯一）',
    `config_value` TEXT COMMENT '配置值（JSON格式或普通字符串）',
    `description` VARCHAR(500) COMMENT '配置描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `config_type` VARCHAR(20) COMMENT '配置类型：threshold-阈值，list-列表（IP白名单/黑名单等），switch-开关',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_status` (`status`),
    KEY `idx_config_type` (`config_type`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录风险配置表';

-- 插入默认风险配置
INSERT INTO `sys_login_risk_config` (`config_key`, `config_value`, `description`, `status`, `config_type`, `version`, `tenant_id`, `deleted`) VALUES
('failed_login_threshold', '5', '登录失败次数阈值（超过此次数将锁定账户）', 1, 'threshold', 0, 1, 0),
('failed_login_lock_duration', '1800', '账户锁定时长（秒，默认30分钟）', 1, 'threshold', 0, 1, 0),
('failed_login_time_window', '1800', '登录失败统计时间窗口（秒，默认30分钟）', 1, 'threshold', 0, 1, 0),
('ip_anomaly_enabled', 'true', 'IP异常检测开关', 1, 'switch', 0, 1, 0),
('ip_anomaly_block', 'false', 'IP异常时是否阻止登录（false-仅记录，true-阻止）', 1, 'switch', 0, 1, 0),
('location_anomaly_enabled', 'true', '异地登录检测开关', 1, 'switch', 0, 1, 0),
('location_anomaly_distance', '1000', '异地登录距离阈值（公里）', 1, 'threshold', 0, 1, 0),
('location_anomaly_block', 'false', '异地登录时是否阻止登录（false-仅记录，true-阻止）', 1, 'switch', 0, 1, 0),
('device_anomaly_enabled', 'true', '设备异常检测开关', 1, 'switch', 0, 1, 0),
('device_anomaly_block', 'false', '设备异常时是否阻止登录（false-仅记录，true-阻止）', 1, 'switch', 0, 1, 0),
('ip_whitelist', '[]', 'IP白名单（JSON数组）', 1, 'list', 0, 1, 0),
('ip_blacklist', '[]', 'IP黑名单（JSON数组）', 1, 'list', 0, 1, 0)
ON DUPLICATE KEY UPDATE `config_key` = VALUES(`config_key`);

-- 创建用户IP登录限制表
CREATE TABLE IF NOT EXISTS `sys_user_ip_limit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `allowed_ips` TEXT COMMENT '允许登录的IP地址（支持多个，用逗号分隔，支持CIDR格式）',
    `limit_type` TINYINT DEFAULT 0 COMMENT '限制类型：0-白名单（仅允许列表中的IP），1-黑名单（禁止列表中的IP）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_limit_type` (`limit_type`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户IP登录限制表';

-- 创建用户2FA（双因素认证）表
CREATE TABLE IF NOT EXISTS `sys_user_2fa` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `secret_key` VARCHAR(255) NOT NULL COMMENT '2FA密钥（加密存储）',
    `enabled` TINYINT DEFAULT 0 COMMENT '是否启用：0-未启用，1-已启用',
    `backup_codes` TEXT COMMENT '备用验证码（用于紧急情况，JSON数组格式，加密存储）',
    `last_verified_time` DATETIME COMMENT '最后验证时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_enabled` (`enabled`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户2FA（双因素认证）表';

-- ========== 添加外键约束（在所有表创建完成后） ==========
-- 注意：由于 sys_user 和 agent 表存在循环依赖，需要在所有表创建完成后再添加外键约束
-- 如果外键已存在会报错，但由于设置了 continue-on-error: true，不会影响其他操作

-- 为 sys_user 表添加对 agent 表的外键约束
ALTER TABLE `sys_user` ADD CONSTRAINT `fk_sys_user_agent` FOREIGN KEY (`agent_id`) REFERENCES `agent` (`id`) ON DELETE SET NULL;

-- ========== 确保超级管理员拥有所有权限 ==========
-- 此 SQL 语句确保 admin 角色关联所有未删除的权限
-- 每次启动应用时都会执行，确保新添加的权限自动关联到 admin 角色
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT r.id, p.id FROM sys_role r, sys_permission p 
WHERE r.code = 'admin' AND p.deleted = 0
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

