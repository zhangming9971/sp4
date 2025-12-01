-- ========== 新闻功能初始化脚本 ==========
-- 注意：此脚本会在应用启动时自动执行
-- 使用 CREATE TABLE IF NOT EXISTS 确保可以安全重复执行

-- ========== 新闻表 ==========

-- 新闻表
CREATE TABLE IF NOT EXISTS `h5_news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `title` VARCHAR(200) NOT NULL COMMENT '新闻标题',
    `subtitle` VARCHAR(200) COMMENT '新闻副标题',
    `summary` VARCHAR(500) COMMENT '新闻摘要',
    `content` TEXT COMMENT '新闻内容（HTML格式）',
    `cover_image` VARCHAR(500) COMMENT '封面图片URL',
    `category_id` BIGINT COMMENT '新闻分类ID',
    `category_name` VARCHAR(50) COMMENT '新闻分类名称',
    `author` VARCHAR(50) COMMENT '作者',
    `source` VARCHAR(100) COMMENT '来源',
    `tags` VARCHAR(200) COMMENT '标签（多个标签用逗号分隔）',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
    `is_hot` TINYINT DEFAULT 0 COMMENT '是否热门：0-否，1-是',
    `publish_status` TINYINT DEFAULT 0 COMMENT '发布状态：0-草稿，1-已发布，2-已下架',
    `publish_time` DATETIME COMMENT '发布时间',
    `sort_order` INT DEFAULT 0 COMMENT '排序号（数字越大越靠前）',
    `external_url` VARCHAR(500) COMMENT '外部链接（如果有，点击后跳转到外部链接）',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(500) COMMENT 'SEO描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_publish_status` (`publish_status`),
    KEY `idx_publish_time` (`publish_time`),
    KEY `idx_is_top` (`is_top`),
    KEY `idx_is_recommend` (`is_recommend`),
    KEY `idx_is_hot` (`is_hot`),
    KEY `idx_sort_order` (`sort_order`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`),
    -- 组合索引：优化常用查询场景，满足 IllegalSQLInnerInterceptor 的要求
    KEY `idx_deleted_publish_status` (`deleted`, `publish_status`),
    KEY `idx_deleted_publish_status_time` (`deleted`, `publish_status`, `publish_time`),
    KEY `idx_deleted_category_status` (`deleted`, `category_id`, `publish_status`),
    FULLTEXT KEY `ft_title_content` (`title`, `content`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='新闻表';

-- 新闻分类表
CREATE TABLE IF NOT EXISTS `h5_news_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `code` VARCHAR(50) COMMENT '分类编码（唯一）',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID（0表示顶级分类）',
    `icon` VARCHAR(200) COMMENT '分类图标URL',
    `description` VARCHAR(500) COMMENT '分类描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序号（数字越大越靠前）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='新闻分类表';

-- 插入默认新闻分类
INSERT INTO `h5_news_category` (`name`, `code`, `parent_id`, `description`, `sort_order`, `status`, `version`, `deleted`, `tenant_id`) 
VALUES 
('综合新闻', 'general', 0, '综合类新闻', 1, 1, 0, 0, 1),
('科技资讯', 'tech', 0, '科技类新闻', 2, 1, 0, 0, 1),
('财经新闻', 'finance', 0, '财经类新闻', 3, 1, 0, 0, 1),
('娱乐新闻', 'entertainment', 0, '娱乐类新闻', 4, 1, 0, 0, 1),
('体育新闻', 'sports', 0, '体育类新闻', 5, 1, 0, 0, 1)
ON DUPLICATE KEY UPDATE `code` = VALUES(`code`);

-- 插入示例新闻数据
INSERT INTO `h5_news` (
    `title`, `subtitle`, `summary`, `content`, `cover_image`, 
    `category_id`, `category_name`, `author`, `source`, `tags`,
    `view_count`, `like_count`, `comment_count`, 
    `is_top`, `is_recommend`, `is_hot`, 
    `publish_status`, `publish_time`, `sort_order`,
    `version`, `deleted`, `tenant_id`
) VALUES 
(
    '欢迎使用H5新闻系统',
    '系统正式上线',
    '这是一个功能完善的新闻展示系统，支持分类、搜索、推荐等功能。',
    '<p>欢迎使用H5新闻系统！</p><p>本系统提供了完整的新闻展示功能，包括：</p><ul><li>新闻分类管理</li><li>新闻列表展示</li><li>新闻详情查看</li><li>新闻搜索功能</li><li>热门推荐</li></ul>',
    'https://via.placeholder.com/800x400?text=News+Cover',
    1, '综合新闻', '系统管理员', '系统', '系统,新闻',
    0, 0, 0,
    1, 1, 1,
    1, NOW(), 100,
    0, 0, 1
),
(
    '科技前沿：人工智能最新进展',
    'AI技术突破',
    '人工智能技术在各个领域取得了重大突破，为社会发展带来新的机遇。',
    '<p>人工智能技术正在快速发展...</p><p>在医疗、教育、交通等领域都有广泛应用。</p>',
    'https://via.placeholder.com/800x400?text=AI+News',
    2, '科技资讯', '科技记者', '科技日报', '人工智能,科技',
    0, 0, 0,
    0, 1, 1,
    1, NOW(), 90,
    0, 0, 1
),
(
    '财经市场分析：股市走势预测',
    '投资参考',
    '专业分析师对当前股市走势进行深入分析，为投资者提供参考。',
    '<p>当前股市整体呈现震荡走势...</p><p>建议投资者保持谨慎态度，关注市场变化。</p>',
    'https://via.placeholder.com/800x400?text=Finance+News',
    3, '财经新闻', '财经分析师', '财经周刊', '股市,投资',
    0, 0, 0,
    0, 1, 0,
    1, NOW(), 80,
    0, 0, 1
)
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`);

