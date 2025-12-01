-- ========== H5配置初始化脚本 ==========
-- 初始化H5前端所需的基础配置数据
-- 执行前请确保 sys_config 表已创建

-- 基础配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5应用名称', 'h5.app.name', 'H5应用', 1, 'h5', 1, 0, 1, 1, 0, 1, 0, 'H5前端应用名称'),
('H5应用版本', 'h5.app.version', '1.0.0', 1, 'h5', 1, 0, 2, 1, 0, 1, 0, 'H5前端应用版本'),
('H5应用描述', 'h5.app.description', '基于Vue3的H5应用', 1, 'h5', 1, 0, 3, 1, 0, 1, 0, 'H5前端应用描述')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- Logo配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5 Logo URL', 'h5.logo.url', 'https://via.placeholder.com/200x60?text=Logo', 1, 'h5', 1, 0, 10, 1, 0, 1, 0, 'H5 Logo图片地址'),
('H5 Logo宽度', 'h5.logo.width', '100', 2, 'h5', 1, 0, 11, 1, 0, 1, 0, 'H5 Logo宽度（像素）'),
('H5 Logo高度', 'h5.logo.height', '100', 2, 'h5', 1, 0, 12, 1, 0, 1, 0, 'H5 Logo高度（像素）'),
('H5 Logo位置', 'h5.logo.position', 'center', 1, 'h5', 1, 0, 13, 1, 0, 1, 0, 'H5 Logo位置：left/center/right')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- Banner配置（JSON格式）
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5 Banner配置', 'h5.banner.items', '[{"id":1,"imageUrl":"https://via.placeholder.com/750x300?text=Banner1","linkUrl":"/detail/1","linkType":"page","title":"Banner标题1","description":"Banner描述1"},{"id":2,"imageUrl":"https://via.placeholder.com/750x300?text=Banner2","linkUrl":"/detail/2","linkType":"page","title":"Banner标题2","description":"Banner描述2"},{"id":3,"imageUrl":"https://via.placeholder.com/750x300?text=Banner3","linkUrl":"https://example.com","linkType":"url","title":"Banner标题3","description":"Banner描述3"}]', 4, 'h5', 1, 0, 20, 1, 0, 1, 0, 'H5 Banner轮播图配置（JSON数组）'),
('H5 Banner自动播放', 'h5.banner.autoplay', 'true', 3, 'h5', 1, 0, 21, 1, 0, 1, 0, 'H5 Banner是否自动播放'),
('H5 Banner播放间隔', 'h5.banner.interval', '3000', 2, 'h5', 1, 0, 22, 1, 0, 1, 0, 'H5 Banner播放间隔（毫秒）'),
('H5 Banner指示器', 'h5.banner.indicator', 'true', 3, 'h5', 1, 0, 23, 1, 0, 1, 0, 'H5 Banner是否显示指示器')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 首页金刚区配置（JSON格式）
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5首页金刚区配置', 'h5.home.grid.items', '[{"id":1,"name":"订单","nameKey":"orders","icon":"https://via.placeholder.com/60x60?text=订单","iconType":"image","linkUrl":"/profile/orders","linkType":"page","badge":null},{"id":2,"name":"收藏","nameKey":"favorites","icon":"https://via.placeholder.com/60x60?text=收藏","iconType":"image","linkUrl":"/profile/favorites","linkType":"page","badge":null},{"id":3,"name":"优惠券","nameKey":"coupons","icon":"https://via.placeholder.com/60x60?text=优惠券","iconType":"image","linkUrl":"/profile/coupons","linkType":"page","badge":null},{"id":4,"name":"地址","nameKey":"addresses","icon":"https://via.placeholder.com/60x60?text=地址","iconType":"image","linkUrl":"/profile/addresses","linkType":"page","badge":null},{"id":5,"name":"消息","nameKey":"messages","icon":"https://via.placeholder.com/60x60?text=消息","iconType":"image","linkUrl":"/message","linkType":"page","badge":"new"},{"id":6,"name":"搜索","nameKey":"search","icon":"https://via.placeholder.com/60x60?text=搜索","iconType":"image","linkUrl":"/search","linkType":"page","badge":null},{"id":7,"name":"反馈","nameKey":"feedback","icon":"https://via.placeholder.com/60x60?text=反馈","iconType":"image","linkUrl":"/feedback","linkType":"page","badge":null},{"id":8,"name":"更多","nameKey":"more","icon":"https://via.placeholder.com/60x60?text=更多","iconType":"image","linkUrl":"/profile/settings","linkType":"page","badge":null}]', 4, 'h5', 1, 0, 30, 1, 0, 1, 0, 'H5首页金刚区配置（JSON数组）'),
('H5首页金刚区列数', 'h5.home.grid.columns', '4', 2, 'h5', 1, 0, 31, 1, 0, 1, 0, 'H5首页金刚区列数')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 个人中心金刚区配置（JSON格式）
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5个人中心金刚区配置', 'h5.profile.grid.items', '[{"id":1,"name":"我的订单","nameKey":"orders","icon":"https://via.placeholder.com/60x60?text=订单","iconType":"image","linkUrl":"/profile/orders","linkType":"page","badge":null},{"id":2,"name":"我的收藏","nameKey":"favorites","icon":"https://via.placeholder.com/60x60?text=收藏","iconType":"image","linkUrl":"/profile/favorites","linkType":"page","badge":null},{"id":3,"name":"我的优惠券","nameKey":"coupons","icon":"https://via.placeholder.com/60x60?text=优惠券","iconType":"image","linkUrl":"/profile/coupons","linkType":"page","badge":null},{"id":4,"name":"地址管理","nameKey":"addresses","icon":"https://via.placeholder.com/60x60?text=地址","iconType":"image","linkUrl":"/profile/addresses","linkType":"page","badge":null}]', 4, 'h5', 1, 0, 40, 1, 0, 1, 0, 'H5个人中心金刚区配置（JSON数组）'),
('H5个人中心金刚区列数', 'h5.profile.grid.columns', '4', 2, 'h5', 1, 0, 41, 1, 0, 1, 0, 'H5个人中心金刚区列数')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- Tab配置（JSON格式）
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5 Tab配置', 'h5.tab.items', '[{"name":"首页","nameKey":"home","icon":"home-o","path":"/home"},{"name":"我的","nameKey":"profile","icon":"user-o","path":"/profile"}]', 4, 'h5', 1, 0, 50, 1, 0, 1, 0, 'H5底部导航栏配置（JSON数组）'),
('H5 Tab位置', 'h5.tab.position', 'bottom', 1, 'h5', 1, 0, 51, 1, 0, 1, 0, 'H5 Tab位置：top/bottom')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 个人中心配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5个人中心显示头像', 'h5.profile.showAvatar', '1', 2, 'h5', 1, 0, 60, 1, 0, 1, 0, 'H5个人中心是否显示头像：0-否，1-是'),
('H5个人中心头像大小', 'h5.profile.avatarSize', '60', 2, 'h5', 1, 0, 61, 1, 0, 1, 0, 'H5个人中心头像大小（像素）'),
('H5个人中心头像圆角', 'h5.profile.avatarBorderRadius', '8', 2, 'h5', 1, 0, 62, 1, 0, 1, 0, 'H5个人中心头像圆角（像素，-1表示圆形）'),
('H5个人中心显示用户名', 'h5.profile.showUsername', '1', 2, 'h5', 1, 0, 63, 1, 0, 1, 0, 'H5个人中心是否显示用户名：0-否，1-是'),
('H5个人中心显示用户ID', 'h5.profile.showUserId', '1', 2, 'h5', 1, 0, 64, 1, 0, 1, 0, 'H5个人中心是否显示用户ID：0-否，1-是'),
('H5个人中心显示会员等级', 'h5.profile.showMemberLevel', '1', 2, 'h5', 1, 0, 65, 1, 0, 1, 0, 'H5个人中心是否显示会员等级：0-否，1-是'),
('H5个人中心菜单列表', 'h5.profile.menuList', '[{"id":1,"name":"我的订单","nameKey":"orders","iconUrl":"https://via.placeholder.com/24x24?text=订单","linkUrl":"/profile/orders","linkType":"page","showArrow":1,"badge":null,"rightText":null},{"id":2,"name":"我的收藏","nameKey":"favorites","iconUrl":"https://via.placeholder.com/24x24?text=收藏","linkUrl":"/profile/favorites","linkType":"page","showArrow":1,"badge":null,"rightText":null},{"id":3,"name":"地址管理","nameKey":"addresses","iconUrl":"https://via.placeholder.com/24x24?text=地址","linkUrl":"/profile/addresses","linkType":"page","showArrow":1,"badge":null,"rightText":null},{"id":4,"name":"我的优惠券","nameKey":"coupons","iconUrl":"https://via.placeholder.com/24x24?text=优惠券","linkUrl":"/profile/coupons","linkType":"page","showArrow":1,"badge":null,"rightText":null},{"id":5,"name":"编辑个人信息","nameKey":"editProfile","iconUrl":"https://via.placeholder.com/24x24?text=编辑","linkUrl":"/profile/edit","linkType":"page","showArrow":1,"badge":null,"rightText":null}]', 4, 'h5', 1, 0, 66, 1, 0, 1, 0, 'H5个人中心菜单列表（JSON数组）')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 系统设置菜单配置（JSON格式）
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5系统设置菜单显示', 'h5.systemMenu.showSystemMenu', '1', 2, 'h5', 1, 0, 70, 1, 0, 1, 0, 'H5系统设置菜单是否显示：0-否，1-是'),
('H5系统设置菜单列表', 'h5.systemMenu.menuList', '[{"id":1,"name":"系统设置","nameKey":"settings","iconUrl":"https://via.placeholder.com/24x24?text=设置","linkUrl":"/profile/settings","linkType":"page","showArrow":1,"badge":null,"rightText":null,"requireLogin":1},{"id":2,"name":"关于我们","nameKey":"about","iconUrl":"https://via.placeholder.com/24x24?text=关于","linkUrl":"https://example.com/about","linkType":"url","showArrow":1,"badge":null,"rightText":null,"requireLogin":0}]', 4, 'h5', 1, 0, 71, 1, 0, 1, 0, 'H5系统设置菜单列表（JSON数组）')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 系统配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5系统标题', 'h5.system.title', 'H5应用', 1, 'h5', 1, 0, 80, 1, 0, 1, 0, 'H5系统标题'),
('H5系统版本', 'h5.system.version', '1.0.0', 1, 'h5', 1, 0, 81, 1, 0, 1, 0, 'H5系统版本'),
('H5系统描述', 'h5.system.description', '基于Vue3的H5应用', 1, 'h5', 1, 0, 82, 1, 0, 1, 0, 'H5系统描述')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 主题样式配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5字体配置', 'h5.theme.fontFamily', '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif', 1, 'h5', 1, 0, 150, 1, 0, 1, 0, 'H5全局字体配置（CSS font-family值）'),
('H5字体大小', 'h5.theme.fontSize', '14', 2, 'h5', 1, 0, 151, 1, 0, 1, 0, 'H5全局字体大小（像素，默认14px）'),
('H5主色调', 'h5.theme.primaryColor', '#1989fa', 1, 'h5', 1, 0, 152, 1, 0, 1, 0, 'H5主色调（CSS颜色值，如#1989fa）'),
('H5副色调配置1', 'h5.theme.secondaryColor1', '#07c160', 1, 'h5', 1, 0, 153, 1, 0, 1, 0, 'H5副色调配置1（CSS颜色值，如#07c160）'),
('H5副色调配置2', 'h5.theme.secondaryColor2', '#ff976a', 1, 'h5', 1, 0, 154, 1, 0, 1, 0, 'H5副色调配置2（CSS颜色值，如#ff976a）')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 登录配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5启用密码登录', 'h5.login.enablePasswordLogin', 'true', 3, 'h5', 1, 0, 90, 1, 0, 1, 0, 'H5是否启用密码登录'),
('H5启用短信登录', 'h5.login.enableSmsLogin', 'false', 3, 'h5', 1, 0, 91, 1, 0, 1, 0, 'H5是否启用短信验证码登录'),
('H5启用邮箱登录', 'h5.login.enableEmailLogin', 'false', 3, 'h5', 1, 0, 92, 1, 0, 1, 0, 'H5是否启用邮箱登录'),
('H5启用用户名登录', 'h5.login.enableUsernameLogin', 'true', 3, 'h5', 1, 0, 93, 1, 0, 1, 0, 'H5是否启用用户名登录')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 注册配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5启用用户名注册', 'h5.register.enableUsernameRegister', 'true', 3, 'h5', 1, 0, 100, 1, 0, 1, 0, 'H5是否启用用户名注册'),
('H5启用邮箱注册', 'h5.register.enableEmailRegister', 'false', 3, 'h5', 1, 0, 101, 1, 0, 1, 0, 'H5是否启用邮箱注册'),
('H5启用手机号注册', 'h5.register.enablePhoneRegister', 'false', 3, 'h5', 1, 0, 102, 1, 0, 1, 0, 'H5是否启用手机号注册'),
('H5启用验证码', 'h5.register.enableVerificationCode', 'false', 3, 'h5', 1, 0, 103, 1, 0, 1, 0, 'H5注册是否启用验证码'),
('H5启用代理邀请码', 'h5.register.enableAgentInviteCode', 'false', 3, 'h5', 1, 0, 104, 1, 0, 1, 0, 'H5注册是否启用代理邀请码')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 验证方式配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5注册验证码类型', 'h5.verification.registerCodeType', 'sms', 1, 'h5', 1, 0, 110, 1, 0, 1, 0, 'H5注册验证码类型：sms/email'),
('H5登录验证码类型', 'h5.verification.loginCodeType', 'sms', 1, 'h5', 1, 0, 111, 1, 0, 1, 0, 'H5登录验证码类型：sms/email'),
('H5重置密码验证码类型', 'h5.verification.resetPasswordCodeType', 'sms', 1, 'h5', 1, 0, 112, 1, 0, 1, 0, 'H5重置密码验证码类型：sms/email')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 登录页面配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5登录页面Logo URL', 'h5.login.logoUrl', '', 1, 'h5', 1, 0, 120, 1, 0, 1, 0, 'H5登录页面Logo图片地址（为空则使用全局Logo）'),
('H5登录页面背景图片URL', 'h5.login.backgroundImageUrl', '', 1, 'h5', 1, 0, 121, 1, 0, 1, 0, 'H5登录页面背景图片地址（为空则使用默认渐变背景）'),
('H5登录页面背景颜色', 'h5.login.backgroundColor', '', 1, 'h5', 1, 0, 122, 1, 0, 1, 0, 'H5登录页面背景颜色（CSS颜色值，如#667eea）'),
('H5登录页面显示Logo', 'h5.login.showLogo', 'true', 3, 'h5', 1, 0, 123, 1, 0, 1, 0, 'H5登录页面是否显示Logo')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 注册页面配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5注册页面Logo URL', 'h5.register.logoUrl', '', 1, 'h5', 1, 0, 130, 1, 0, 1, 0, 'H5注册页面Logo图片地址（为空则使用全局Logo）'),
('H5注册页面背景图片URL', 'h5.register.backgroundImageUrl', '', 1, 'h5', 1, 0, 131, 1, 0, 1, 0, 'H5注册页面背景图片地址（为空则使用默认渐变背景）'),
('H5注册页面背景颜色', 'h5.register.backgroundColor', '', 1, 'h5', 1, 0, 132, 1, 0, 1, 0, 'H5注册页面背景颜色（CSS颜色值）'),
('H5注册页面显示Logo', 'h5.register.showLogo', 'true', 3, 'h5', 1, 0, 133, 1, 0, 1, 0, 'H5注册页面是否显示Logo')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 协议配置
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `config_type`, `config_group`, `is_system`, `is_encrypted`, `sort`, `status`, `version`, `tenant_id`, `deleted`, `remark`) 
VALUES 
('H5用户协议标题', 'h5.agreement.userAgreement.title', '用户协议', 1, 'h5', 1, 0, 140, 1, 0, 1, 0, 'H5用户协议标题'),
('H5用户协议内容', 'h5.agreement.userAgreement.content', '欢迎使用本应用。在使用本应用前，请仔细阅读本用户协议。', 1, 'h5', 1, 0, 141, 1, 0, 1, 0, 'H5用户协议内容'),
('H5用户协议URL', 'h5.agreement.userAgreement.url', '/agreement/user', 1, 'h5', 1, 0, 142, 1, 0, 1, 0, 'H5用户协议页面URL'),
('H5隐私政策标题', 'h5.agreement.privacyPolicy.title', '隐私政策', 1, 'h5', 1, 0, 143, 1, 0, 1, 0, 'H5隐私政策标题'),
('H5隐私政策内容', 'h5.agreement.privacyPolicy.content', '我们非常重视您的隐私保护。本隐私政策说明了我们如何收集、使用和保护您的个人信息。', 1, 'h5', 1, 0, 144, 1, 0, 1, 0, 'H5隐私政策内容'),
('H5隐私政策URL', 'h5.agreement.privacyPolicy.url', '/agreement/privacy', 1, 'h5', 1, 0, 145, 1, 0, 1, 0, 'H5隐私政策页面URL'),
('H5注册时要求同意协议', 'h5.agreement.requireAgreementOnRegister', 'true', 3, 'h5', 1, 0, 146, 1, 0, 1, 0, 'H5注册时是否要求同意用户协议和隐私政策'),
('H5登录时要求同意协议', 'h5.agreement.requireAgreementOnLogin', 'false', 3, 'h5', 1, 0, 147, 1, 0, 1, 0, 'H5登录时是否要求同意用户协议和隐私政策'),
('H5协议显示方式', 'h5.agreement.displayMode', 'checkbox', 1, 'h5', 1, 0, 148, 1, 0, 1, 0, 'H5协议显示方式：checkbox（复选框）/link（链接）')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = CURRENT_TIMESTAMP;

-- 初始化完成提示
SELECT 'H5配置初始化完成！' AS message;

