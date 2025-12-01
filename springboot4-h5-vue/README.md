# SpringBoot4 H5前端项目

基于 Vue 3 + Vite + Vant 构建的高性能H5前端项目。

> **版本**: v1.0.0  
> **最后更新**: 2024-01-01  
> **维护状态**: 活跃开发中

## 技术栈

- **Vue 3.5+** - 渐进式 JavaScript 框架
- **Vite 5+** - 下一代前端构建工具
- **Vant 4** - 移动端Vue组件库
- **Vue Router 4** - 官方路由管理器
- **Pinia 2.7+** - 新一代状态管理库
- **Axios 1.6+** - HTTP 客户端

## 项目特性

### 核心特性

- ✅ **配置驱动**: 所有配置从后端API获取，前端不硬编码任何配置项
- ✅ **用户认证**: JWT Token登录、自动刷新、登录状态持久化
- ✅ **用户管理**: 注册、登录、个人信息管理、密码修改
- ✅ **密码重置**: 忘记密码、重置密码功能，支持邮箱/手机号验证
- ✅ **错误处理**: 完善的错误页面（404、500、网络错误）和错误处理机制
- ✅ **配置展示**: Logo、Banner、Grid、TabBar等组件全部从配置获取
- ✅ **响应式设计**: 适配不同尺寸的移动设备
- ✅ **性能优化**: 路由懒加载、配置缓存、图片懒加载
- ✅ **工具函数**: 丰富的工具函数（设备检测、剪贴板、URL处理、日期格式化、字符串处理等）
- ✅ **组合式函数**: 可复用的组合式函数（useDevice、useClipboard、useNetwork等）
- ✅ **UI组件**: 空状态组件、增强的Loading组件、语言切换组件
- ✅ **组件封装**: 封装了Toast、Dialog、Search、Button、Cell等常用组件，支持从后端配置获取样式
- ✅ **日志管理**: 统一的日志工具类，支持日志级别控制和环境区分
- ✅ **错误处理**: 完善的错误处理机制和错误上报功能
- ✅ **动画效果**: 流畅的页面过渡动画
- ✅ **市场功能**: 加密货币市场展示，包括市场列表、币种详情、K线图、实时价格推送
- ✅ **WebSocket支持**: 实时数据推送，支持自动重连和心跳机制

### 配置管理

所有UI配置都从后端API获取：
- Logo配置（位置、大小、圆角等）
- Banner配置（轮播列表、自动播放等）
- Grid配置（首页和个人中心金刚区）
- TabBar配置（底部导航栏）
- Profile配置（个人中心显示规则）
- 系统设置菜单配置
- 组件样式配置（Toast、Dialog、Button、Cell等所有组件）
- 主题配置（字体、颜色、大小等）

## 快速开始

### 前置要求

- Node.js >= 16.0.0
- npm >= 7.0.0 或 yarn >= 1.22.0

### 安装依赖

```bash
cd springboot4-h5-vue
npm install
```

### 开发环境

```bash
npm run dev
```

访问 http://localhost:5173

**注意**: 确保后端服务已启动，API地址配置在 `.env.development` 中。

### 构建生产版本

```bash
npm run build
```

构建产物在 `dist` 目录。

### 预览生产版本

```bash
npm run preview
```

### 代码检查

```bash
npm run lint
```

## 项目结构

```
springboot4-h5-vue/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口封装
│   │   ├── auth.js        # 认证相关API
│   │   ├── user.js        # 用户相关API
│   │   └── config.js      # 配置相关API
│   ├── assets/            # 资源文件
│   │   ├── images/        # 图片
│   │   ├── styles/        # 样式文件
│   │   └── fonts/         # 字体
│   ├── components/        # 公共组件
│   │   ├── Logo.vue       # Logo组件
│   │   ├── Banner.vue     # Banner轮播组件
│   │   ├── Grid.vue       # 金刚区组件
│   │   ├── TabBar.vue     # 底部导航栏组件
│   │   ├── Header.vue     # 顶部导航栏组件
│   │   ├── Dialog.vue     # 对话框组件
│   │   ├── Search.vue      # 搜索组件
│   │   ├── Button.vue     # 按钮组件
│   │   ├── Cell.vue       # 单元格组件
│   │   ├── CellGroup.vue   # 单元格组组件
│   │   ├── Badge.vue       # 徽标组件
│   │   ├── Tag.vue         # 标签组件
│   │   ├── NoticeBar.vue   # 通知栏组件
│   │   ├── PullRefresh.vue # 下拉刷新组件
│   │   └── Loading.vue     # 加载组件
│   ├── composables/       # 组合式函数
│   ├── layouts/           # 布局组件
│   ├── router/            # 路由配置
│   ├── stores/            # Pinia状态管理
│   │   ├── auth.js        # 认证状态
│   │   ├── user.js        # 用户信息
│   │   └── config.js      # 配置信息
│   ├── utils/             # 工具函数
│   │   ├── request.js     # Axios封装
│   │   ├── storage.js     # 本地存储
│   │   ├── toast.js       # Toast工具类
│   │   ├── dialog.js      # Dialog工具类
│   │   ├── logger.js      # 日志工具类
│   │   └── error.js       # 错误处理工具
│   ├── views/             # 页面组件
│   │   ├── auth/          # 认证相关页面
│   │   ├── home/          # 首页
│   │   ├── profile/       # 个人中心
│   │   └── error/         # 错误页面
│   ├── App.vue
│   └── main.js
├── .env.development       # 开发环境配置
├── .env.production        # 生产环境配置
├── vite.config.js         # Vite配置
└── package.json
```

## API接口

### 认证接口

- `POST /api/h5/auth/login` - 登录
- `POST /api/h5/auth/logout` - 登出
- `POST /api/h5/auth/refresh` - 刷新Token
- `POST /api/h5/auth/send-reset-code` - 发送重置密码验证码
- `POST /api/h5/auth/verify-reset-code` - 验证重置密码验证码
- `POST /api/h5/auth/reset-password` - 重置密码

### 用户接口

- `POST /api/h5/user/register` - 注册
- `GET /api/h5/user/me` - 获取当前用户信息
- `PUT /api/h5/user/me` - 更新用户信息
- `PUT /api/h5/user/password` - 修改密码
- `GET /api/h5/user/check-username` - 检查用户名
- `GET /api/h5/user/check-email` - 检查邮箱
- `GET /api/h5/user/check-phone` - 检查手机号

### 配置接口

- `GET /api/h5/config/full` - 获取完整配置
- `GET /api/h5/config/default` - 获取默认配置
- `GET /api/h5/config/base` - 基础配置
- `GET /api/h5/config/logo` - Logo配置
- `GET /api/h5/config/banner` - Banner配置
- `GET /api/h5/config/home-grid` - 首页金刚区配置
- `GET /api/h5/config/profile-grid` - 个人中心金刚区配置
- `GET /api/h5/config/tab` - Tab配置
- `GET /api/h5/config/profile` - 个人中心配置
- `GET /api/h5/config/system-menu` - 系统设置菜单配置

### 市场接口

- `GET /api/h5/market/list` - 获取市场列表（支持排序、搜索、分页）
- `GET /api/h5/market/detail/:symbol` - 获取币种详情
- `GET /api/h5/market/price-history/:symbol` - 获取价格历史（K线数据）
- `GET /api/h5/market/overview` - 获取市场概览
- `GET /api/h5/market/trending` - 获取热门币种
- `POST /api/h5/market/prices` - 获取实时价格（批量）
- `POST /api/h5/market/favorite` - 添加自选币种
- `DELETE /api/h5/market/favorite/:symbol` - 移除自选币种
- `GET /api/h5/market/favorites` - 获取自选列表
- `WS /api/h5/market/ws` - WebSocket实时价格推送

### 新闻接口

- `GET /api/h5/news/list` - 获取新闻列表
- `GET /api/h5/news/:id` - 获取新闻详情
- `GET /api/h5/news/categories` - 获取新闻分类
- `GET /api/h5/news/search` - 搜索新闻
- `GET /api/h5/news/recommend` - 获取推荐新闻
- `GET /api/h5/news/hot` - 获取热门新闻
- `GET /api/h5/news/top` - 获取置顶新闻
- `POST /api/h5/news/:id/like` - 点赞新闻

### 消息接口

- `GET /api/h5/message/list` - 获取消息列表
- `GET /api/h5/message/:id` - 获取消息详情
- `PUT /api/h5/message/:id/read` - 标记消息已读
- `PUT /api/h5/message/read-all` - 标记所有消息已读

### 搜索接口

- `GET /api/h5/search` - 全局搜索

### 反馈接口

- `POST /api/h5/feedback` - 提交反馈
- `GET /api/h5/feedback/list` - 获取反馈列表

## 环境变量

### 开发环境 (.env.development)

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_API_TIMEOUT=30000
```

### 生产环境 (.env.production)

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_API_TIMEOUT=30000
```

## 新增功能

### 1. 错误处理和错误页面

- **500错误页面** (`/error/500`) - 服务器错误提示页面
- **网络错误页面** (`/error/network`) - 网络连接失败提示页面
- **通用错误组件** (`Error.vue`) - 可配置的错误显示组件
- **错误处理工具** (`utils/error.js`) - 统一的错误码映射和错误信息处理

### 2. 密码重置功能

- **忘记密码页面** (`/auth/forgot-password`) - 输入邮箱/手机号，发送验证码
- **重置密码页面** (`/auth/reset-password`) - 验证码验证，设置新密码
- **API接口** - 完整的密码重置流程API

### 3. 工具函数库

- **设备检测** (`utils/device.js`) - 检测移动设备、iOS/Android、浏览器类型等
- **剪贴板操作** (`utils/copy.js`) - 复制/读取剪贴板内容
- **URL处理** (`utils/url.js`) - URL参数解析、构建、编码/解码
- **日期处理增强** (`utils/date.js`) - 相对时间显示、日期格式化等
- **字符串处理** (`utils/string.js`) - 字符串截断、脱敏、格式化等

### 4. 组合式函数

- **useDevice** - 设备信息检测，响应式窗口尺寸
- **useClipboard** - 剪贴板操作，带成功提示
- **useNetwork** - 网络状态检测，在线/离线监听

### 5. UI组件增强

- **Empty组件** - 空状态显示组件，支持自定义图标、文字、操作按钮
- **Loading组件增强** - 支持全屏遮罩、内联显示等多种模式
- **LanguageSwitcher组件** - 语言切换组件（为国际化做准备）

### 6. 动画效果

- **页面过渡动画** - 淡入淡出、滑动、缩放等多种动画效果
- **流畅交互** - 优化的用户体验

## 性能优化

### 1. 图片懒加载
- 使用 `Intersection Observer` API 实现图片懒加载
- 自定义指令 `v-lazy` 简化使用
- 提前50px开始加载，提升用户体验

### 2. 骨架屏
- 提供 `Skeleton` 和 `SkeletonScreen` 组件
- 在配置加载时显示骨架屏，避免页面闪烁
- 支持多种骨架屏类型（文本、头像、图片、按钮等）

### 3. 防抖和节流
- 提供 `debounce` 和 `throttle` 工具函数
- 优化滚动、输入等高频事件处理

### 4. 代码分割
- 路由懒加载，按需加载页面组件
- 减少首屏加载时间

### 5. 配置缓存
- 配置信息缓存到 localStorage
- 支持过期时间和强制刷新
- 减少重复请求

### 6. 图片优化
- 支持图片压缩
- 支持获取图片信息
- 图片加载错误处理

### 7. 国际化支持（可选）

- **语言文件** - 已创建中文和英文语言包
- **国际化配置** - 基础配置已就绪
- **启用方式**: 运行 `npm install vue-i18n@^9.13.1` 安装依赖，然后在 `src/i18n/index.js` 中取消注释即可使用

## 功能特性详解

### 1. 配置驱动架构

所有UI配置都从后端API动态获取：

- **Logo配置**: 位置、大小、圆角、显示/隐藏等
- **Banner配置**: 轮播列表、自动播放、指示器、点击跳转等
- **Grid配置**: 首页和个人中心金刚区，支持动态列数、图标、文字、角标等
- **TabBar配置**: 底部导航栏，支持图标、文字、角标、路由跳转等
- **Profile配置**: 个人中心显示规则，头像、用户名、菜单等
- **系统设置菜单**: 动态菜单配置

配置会自动缓存到localStorage，支持强制刷新。

### 2. 认证系统

- JWT Token认证
- 支持用户名/邮箱/手机号三种登录方式
- Token自动刷新机制
- 登录状态持久化
- 路由守卫（未登录自动跳转）

### 3. 用户管理

- 用户注册（支持代理邀请码）
- 实时验证（用户名、邮箱、手机号唯一性检查）
- 个人信息管理
- 密码修改
- 实名认证
- 紧急联系人管理

### 4. 响应式设计

- 移动端优先设计
- 适配不同屏幕尺寸
- 触摸友好的交互设计

## 注意事项

1. **配置驱动**: 所有配置必须从后端获取，前端不硬编码任何配置项
2. **API对接**: 确保所有API接口与后端保持一致
   - 认证接口：`/api/h5/auth/*`
   - 用户接口：`/api/h5/user/*`
   - 配置接口：`/api/h5/config/*`
3. **响应式设计**: 适配不同尺寸的移动设备
4. **性能优化**: 关注首屏加载时间和交互流畅度
   - 配置预加载，避免页面闪烁
   - 配置缓存，减少重复请求
5. **用户体验**: 提供友好的加载、错误、空状态提示
   - 配置加载中的骨架屏
   - 配置加载失败的错误提示
6. **兼容性**: 测试主流移动浏览器（iOS Safari、Android Chrome等）
7. **安全性**: 注意Token安全存储和传输
8. **环境变量**: 根据实际环境配置 `.env.development` 和 `.env.production`

## 开发规范

- 使用 Composition API
- 组件命名使用 PascalCase
- 文件命名使用 kebab-case
- 所有配置从后端获取，不硬编码
- 使用组合式函数（Composables）封装业务逻辑
- 使用 Pinia 进行状态管理

## 核心文件说明

### API封装
- `src/api/auth.js` - 认证相关API（登录、登出、刷新Token）
- `src/api/user.js` - 用户相关API（注册、用户信息、密码修改等）
- `src/api/config.js` - 配置相关API（所有配置从后端获取）

### 状态管理
- `src/stores/auth.js` - 认证状态管理（Token、登录状态）
- `src/stores/user.js` - 用户信息状态管理
- `src/stores/config.js` - 配置状态管理（从后端获取并缓存）

### 组合式函数
- `src/composables/useAuth.js` - 认证相关组合式函数
- `src/composables/useUser.js` - 用户相关组合式函数
- `src/composables/useConfig.js` - 配置相关组合式函数

### 公共组件
- `src/components/Logo.vue` - Logo组件（从配置获取）
- `src/components/Banner.vue` - Banner轮播组件（从配置获取）
- `src/components/Grid.vue` - 金刚区组件（从配置获取）
- `src/components/TabBar.vue` - 底部导航栏组件（从配置获取）
- `src/components/Loading.vue` - 加载组件
- `src/components/Skeleton.vue` - 骨架屏组件
- `src/components/SkeletonScreen.vue` - 完整骨架屏组件

### 工具函数
- `src/utils/request.js` - Axios封装（请求/响应拦截器、Token管理）
- `src/utils/storage.js` - 本地存储封装（支持过期时间）
- `src/utils/validate.js` - 表单验证工具
- `src/utils/format.js` - 格式化工具
- `src/utils/debounce.js` - 防抖和节流工具
- `src/utils/image.js` - 图片处理工具（懒加载、压缩等）

### 自定义指令
- `src/directives/lazy.js` - 图片懒加载指令

## 配置说明

### 重要提示

**所有配置必须从后端获取**，前端不硬编码任何配置项：

1. **Logo配置**: 从 `/api/h5/config/logo` 获取
2. **Banner配置**: 从 `/api/h5/config/banner` 获取
3. **Grid配置**: 从 `/api/h5/config/home-grid` 或 `/api/h5/config/profile-grid` 获取
4. **TabBar配置**: 从 `/api/h5/config/tab` 获取
5. **Profile配置**: 从 `/api/h5/config/profile` 获取
6. **系统设置菜单**: 从 `/api/h5/config/system-menu` 获取

配置会自动缓存到localStorage，支持强制刷新。

## 使用示例

### 在组件中使用配置

```vue
<template>
  <div>
    <!-- Logo组件，自动从配置获取 -->
    <Logo />
    
    <!-- Banner组件，自动从配置获取 -->
    <Banner />
    
    <!-- Grid组件，指定类型 -->
    <Grid type="home" />
    <Grid type="profile" />
    
    <!-- TabBar组件，自动从配置获取 -->
    <TabBar />
  </div>
</template>

<script setup>
import Logo from '@/components/Logo.vue'
import Banner from '@/components/Banner.vue'
import Grid from '@/components/Grid.vue'
import TabBar from '@/components/TabBar.vue'
</script>
```

### 使用骨架屏

```vue
<template>
  <div v-if="loading">
    <SkeletonScreen show-logo show-banner show-grid :grid-columns="4" :grid-rows="2" />
  </div>
  <div v-else>
    <!-- 实际内容 -->
  </div>
</template>

<script setup>
import SkeletonScreen from '@/components/SkeletonScreen.vue'
</script>
```

### 使用图片懒加载

```vue
<template>
  <!-- 使用 v-lazy 指令 -->
  <img v-lazy="imageUrl" alt="图片" />
</template>
```

### 使用防抖和节流

```vue
<script setup>
import { debounce, throttle } from '@/utils/debounce'

// 防抖：延迟执行
const handleSearch = debounce((keyword) => {
  // 搜索逻辑
}, 300)

// 节流：限制执行频率
const handleScroll = throttle(() => {
  // 滚动逻辑
}, 100)
</script>
```

### 使用组合式函数

```vue
<script setup>
import { useAuth } from '@/composables/useAuth'
import { useUser } from '@/composables/useUser'
import { useConfig } from '@/composables/useConfig'

// 认证相关
const { isLoggedIn, login, logout } = useAuth()

// 用户相关
const { userInfo, fetchUserInfo, updateUserInfo } = useUser()

// 配置相关
const { baseConfig, logoConfig, refreshConfig } = useConfig()
</script>
```

## 常见问题

### 1. 配置加载失败

如果配置加载失败，应用会使用缓存的配置。如果缓存也没有，组件会显示默认状态或隐藏。

**解决方案**: 检查后端API是否正常，确保 `/api/h5/config/full` 接口可访问。

### 2. Token过期

Token过期会自动跳转到登录页。可以通过 `useAuth` 组合式函数处理登录逻辑。

**解决方案**: 确保Token刷新机制正常工作，检查 `/api/h5/auth/refresh` 接口。

### 3. 配置更新

配置会在应用启动时自动加载，也可以通过 `useConfig` 组合式函数的 `refreshConfig` 方法手动刷新。

**手动刷新配置**:
```javascript
import { useConfig } from '@/composables/useConfig'
const { refreshConfig } = useConfig()
await refreshConfig(true) // true表示显示提示消息
```

### 4. 跨域问题

开发环境通过Vite代理解决跨域，生产环境需要配置Nginx反向代理或后端CORS。

**开发环境**: 确保 `vite.config.js` 中的代理配置正确。

### 5. 组件不显示

如果组件不显示，检查：
1. 配置是否正确从后端获取
2. 配置中的 `showXxx` 字段是否为1（显示）
3. 配置列表是否为空

## 开发建议

1. **配置优先**: 始终从后端获取配置，不要硬编码
2. **错误处理**: 为所有API调用添加错误处理
3. **用户体验**: 提供加载状态、错误提示、空状态
4. **性能优化**: 使用路由懒加载、配置缓存、图片懒加载
5. **代码规范**: 遵循Vue 3 Composition API最佳实践

## 许可证

MIT License
