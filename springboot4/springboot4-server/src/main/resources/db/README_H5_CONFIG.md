# H5配置初始化说明

## 概述

`init_h5_config.sql` 脚本用于初始化H5前端所需的基础配置数据。这些配置存储在 `sys_config` 表中，通过配置键（config_key）进行访问。

## 配置分类

### 1. 基础配置 (h5.app.*)
- `h5.app.name` - H5应用名称
- `h5.app.version` - H5应用版本
- `h5.app.description` - H5应用描述

### 2. Logo配置 (h5.logo.*)
- `h5.logo.url` - Logo图片地址
- `h5.logo.width` - Logo宽度（像素）
- `h5.logo.height` - Logo高度（像素）
- `h5.logo.position` - Logo位置（left/center/right）

### 3. Banner配置 (h5.banner.*)
- `h5.banner.items` - Banner轮播图配置（JSON数组）
- `h5.banner.autoplay` - 是否自动播放
- `h5.banner.interval` - 播放间隔（毫秒）
- `h5.banner.indicator` - 是否显示指示器

### 4. 首页金刚区配置 (h5.home.grid.*)
- `h5.home.grid.items` - 首页金刚区配置（JSON数组）
- `h5.home.grid.columns` - 列数

### 5. 个人中心金刚区配置 (h5.profile.grid.*)
- `h5.profile.grid.items` - 个人中心金刚区配置（JSON数组）
- `h5.profile.grid.columns` - 列数

### 6. Tab配置 (h5.tab.*)
- `h5.tab.items` - 底部导航栏配置（JSON数组）
- `h5.tab.position` - Tab位置（top/bottom）

### 7. 个人中心配置 (h5.profile.*)
- `h5.profile.showAvatar` - 是否显示头像（0-否，1-是）
- `h5.profile.avatarSize` - 头像大小（像素）
- `h5.profile.avatarBorderRadius` - 头像圆角（像素，-1表示圆形）
- `h5.profile.showUsername` - 是否显示用户名
- `h5.profile.showUserId` - 是否显示用户ID
- `h5.profile.showMemberLevel` - 是否显示会员等级
- `h5.profile.menuList` - 菜单列表（JSON数组）

### 8. 系统设置菜单配置 (h5.systemMenu.*)
- `h5.systemMenu.showSystemMenu` - 是否显示系统设置菜单
- `h5.systemMenu.menuList` - 系统设置菜单列表（JSON数组）

### 9. 系统配置 (h5.system.*)
- `h5.system.title` - 系统标题
- `h5.system.version` - 系统版本
- `h5.system.description` - 系统描述

### 10. 登录配置 (h5.login.*)
- `h5.login.enablePasswordLogin` - 是否启用密码登录
- `h5.login.enableSmsLogin` - 是否启用短信验证码登录
- `h5.login.enableEmailLogin` - 是否启用邮箱登录
- `h5.login.enableUsernameLogin` - 是否启用用户名登录

### 11. 注册配置 (h5.register.*)
- `h5.register.enableUsernameRegister` - 是否启用用户名注册
- `h5.register.enableEmailRegister` - 是否启用邮箱注册
- `h5.register.enablePhoneRegister` - 是否启用手机号注册
- `h5.register.enableVerificationCode` - 是否启用验证码
- `h5.register.enableAgentInviteCode` - 是否启用代理邀请码

### 12. 验证方式配置 (h5.verification.*)
- `h5.verification.registerCodeType` - 注册验证码类型（sms/email）
- `h5.verification.loginCodeType` - 登录验证码类型（sms/email）
- `h5.verification.resetPasswordCodeType` - 重置密码验证码类型（sms/email）

## 使用方法

### 方法1：直接执行SQL脚本

```bash
# 使用MySQL命令行
mysql -u root -p your_database < init_h5_config.sql

# 或使用数据库客户端工具（如Navicat、DBeaver等）执行脚本
```

### 方法2：通过Spring Boot自动初始化

如果项目配置了自动执行SQL脚本，可以在 `application.yml` 中配置：

```yaml
spring:
  sql:
    init:
      mode: always
      data-locations: classpath:db/init_h5_config.sql
```

### 方法3：通过管理后台手动添加

1. 登录管理后台
2. 进入"系统管理" -> "配置管理"
3. 手动添加或修改配置项

## 配置类型说明

- **类型1（字符串）**: 普通文本配置
- **类型2（数字）**: 数值配置
- **类型3（布尔值）**: true/false配置
- **类型4（JSON）**: JSON格式配置，用于复杂数据结构

## JSON配置示例

### Banner配置示例

```json
[
  {
    "id": 1,
    "imageUrl": "https://example.com/banner1.jpg",
    "linkUrl": "/detail/1",
    "linkType": "page",
    "title": "Banner标题1"
  },
  {
    "id": 2,
    "imageUrl": "https://example.com/banner2.jpg",
    "linkUrl": "https://example.com",
    "linkType": "url",
    "title": "Banner标题2"
  }
]
```

### 首页金刚区配置示例

```json
[
  {
    "id": 1,
    "name": "功能1",
    "nameKey": "feature1",
    "icon": "https://example.com/icon1.png",
    "linkUrl": "/feature1",
    "linkType": "page"
  },
  {
    "id": 2,
    "name": "功能2",
    "nameKey": "feature2",
    "icon": "https://example.com/icon2.png",
    "linkUrl": "/feature2",
    "linkType": "page"
  }
]
```

### Tab配置示例

```json
[
  {
    "name": "首页",
    "nameKey": "home",
    "icon": "home-o",
    "path": "/home"
  },
  {
    "name": "我的",
    "nameKey": "profile",
    "icon": "user-o",
    "path": "/profile"
  }
]
```

## 注意事项

1. **重复执行**: 脚本使用 `ON DUPLICATE KEY UPDATE`，可以安全地重复执行，不会产生重复数据
2. **配置分组**: 所有H5配置都使用 `h5` 作为配置分组，便于管理
3. **系统配置**: 所有配置都标记为系统配置（`is_system=1`），防止误删
4. **默认值**: 如果配置不存在，后端会返回默认值，确保前端正常运行
5. **JSON格式**: JSON配置必须使用有效的JSON格式，否则前端解析会失败

## 更新配置

### 通过SQL更新

```sql
UPDATE sys_config 
SET config_value = '新值' 
WHERE config_key = 'h5.app.name';
```

### 通过API更新

```bash
PUT /admin/system/configs/{id}
Content-Type: application/json

{
  "configValue": "新值"
}
```

### 通过管理后台更新

1. 登录管理后台
2. 进入"系统管理" -> "配置管理"
3. 找到对应配置项，点击"编辑"
4. 修改配置值并保存

## 验证配置

执行脚本后，可以通过以下方式验证配置是否生效：

1. **查看数据库**:
   ```sql
   SELECT * FROM sys_config WHERE config_group = 'h5' ORDER BY sort;
   ```

2. **调用API**:
   ```bash
   GET /api/h5/config/full
   ```

3. **查看前端**: 刷新H5前端页面，检查配置是否正确加载

## 故障排查

### 问题1：配置不生效

- 检查配置的 `status` 字段是否为 1（启用）
- 检查配置的 `deleted` 字段是否为 0（未删除）
- 检查配置键（config_key）是否正确

### 问题2：JSON配置解析失败

- 验证JSON格式是否正确
- 检查JSON中是否包含特殊字符需要转义
- 确认配置类型（config_type）是否为 4（JSON）

### 问题3：前端获取不到配置

- 检查后端接口 `/api/h5/config/full` 是否正常返回
- 检查拦截器是否排除了配置接口路径
- 查看后端日志是否有错误信息

## 配置数据补全说明

已为H5配置初始化脚本补全了示例数据，包括：

### 1. Logo配置 ✅
- **Logo URL**: 添加了示例Logo图片地址
  - 默认值: `https://via.placeholder.com/200x60?text=Logo`
  - 说明: 这是占位符图片，实际使用时请替换为真实的Logo图片地址

### 2. Banner配置 ✅
- **Banner轮播图**: 添加了3个示例Banner项
  - Banner 1: 链接到页面 `/detail/1`
  - Banner 2: 链接到页面 `/detail/2`
  - Banner 3: 链接到外部URL `https://example.com`
  - 每个Banner包含: id, imageUrl, linkUrl, linkType, title, description

### 3. 首页金刚区配置 ✅
- **功能入口**: 添加了8个功能入口
  1. 订单 - 跳转到 `/profile/orders`
  2. 收藏 - 跳转到 `/profile/favorites`
  3. 优惠券 - 跳转到 `/profile/coupons`
  4. 地址 - 跳转到 `/profile/addresses`
  5. 消息 - 跳转到 `/message`（带"new"徽章）
  6. 搜索 - 跳转到 `/search`
  7. 反馈 - 跳转到 `/feedback`
  8. 更多 - 跳转到 `/profile/settings`

### 4. 个人中心金刚区配置 ✅
- **功能入口**: 添加了4个功能入口
  1. 我的订单 - 跳转到 `/profile/orders`
  2. 我的收藏 - 跳转到 `/profile/favorites`
  3. 我的优惠券 - 跳转到 `/profile/coupons`
  4. 地址管理 - 跳转到 `/profile/addresses`

### 5. 个人中心菜单列表 ✅
- **菜单项**: 添加了5个菜单项
  1. 我的订单 - `/profile/orders`
  2. 我的收藏 - `/profile/favorites`
  3. 地址管理 - `/profile/addresses`
  4. 我的优惠券 - `/profile/coupons`
  5. 编辑个人信息 - `/profile/edit`

### 6. 系统设置菜单列表 ✅
- **菜单项**: 添加了2个菜单项
  1. 系统设置 - `/profile/settings`（需要登录）
  2. 关于我们 - 外部链接（不需要登录）

## 配置数据检查

### 配置数据完整性检查

根据 `H5ConfigController.getFullConfig()` 方法，应该返回以下8个配置项：

1. ✅ **baseConfig** - 基础配置
2. ✅ **logoConfig** - Logo配置
3. ✅ **bannerConfig** - Banner配置
4. ✅ **homeGridConfig** - 首页金刚区配置
5. ✅ **profileGridConfig** - 个人中心金刚区配置
6. ✅ **tabConfig** - Tab配置
7. ✅ **profileConfig** - 个人中心配置
8. ✅ **systemMenuConfig** - 系统设置菜单配置

**结论**: 所有必需的配置项都已返回 ✅

### 更新现有配置

如果数据库中已有配置数据，可以通过以下方式更新：

1. **通过SQL更新**: 执行UPDATE语句更新配置值
2. **重新执行初始化脚本**: 脚本使用了 `ON DUPLICATE KEY UPDATE`，可以安全地重复执行
3. **通过管理后台**: 登录管理后台，进入"系统管理" -> "配置管理"进行可视化编辑

## 相关文件

- `init_h5_config.sql` - H5配置初始化SQL脚本
- `H5ConfigController.java` - H5配置控制器
- `ConfigService.java` - 配置服务接口
- `ConfigServiceImpl.java` - 配置服务实现

