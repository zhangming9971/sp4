# 系统配置说明

## 配置文件位置

系统配置文件位于 `src/config/index.js`，**所有配置都支持通过环境变量覆盖**。

## 环境变量配置（推荐）

### 1. 创建环境变量文件

在项目根目录创建环境变量文件：

#### `.env.development` (开发环境)
```bash
# API 基础地址（必填）
VITE_API_BASE_URL=http://localhost:8081

# 系统名称（可选）
VITE_SYSTEM_NAME=SpringBoot4 后台管理系统

# 系统描述（可选）
VITE_SYSTEM_DESCRIPTION=基于 Spring Boot 4.0 和 Vue 3 的后台管理系统
```

#### `.env.production` (生产环境)
```bash
# API 基础地址（必填）
VITE_API_BASE_URL=http://localhost:8080

# 系统名称（可选）
VITE_SYSTEM_NAME=SpringBoot4 后台管理系统

# 系统描述（可选）
VITE_SYSTEM_DESCRIPTION=基于 Spring Boot 4.0 和 Vue 3 的后台管理系统
```

### 2. 环境变量说明

所有环境变量必须以 `VITE_` 开头才能在 Vite 项目中使用。

**必填配置：**
- `VITE_API_BASE_URL` - API 基础地址

**可选配置：**
- `VITE_API_TIMEOUT` - API 请求超时时间（毫秒，默认 30000）
- `VITE_SYSTEM_NAME` - 系统名称
- `VITE_SYSTEM_SHORT_NAME` - 系统简称
- `VITE_SYSTEM_VERSION` - 系统版本
- `VITE_SYSTEM_DESCRIPTION` - 系统描述
- `VITE_SYSTEM_KEYWORDS` - 系统关键词
- `VITE_SYSTEM_AUTHOR` - 系统作者
- `VITE_SYSTEM_COPYRIGHT` - 系统版权信息

### 3. 快速开始

1. 复制 `env.example` 文件为 `.env.development` 或 `.env.production`
2. 根据实际情况修改配置值
3. 重启开发服务器使配置生效

**注意：**
- `.env` 文件不应提交到版本控制系统
- 使用 `env.example` 作为模板
- 修改环境变量后需要重启开发服务器

## 配置项说明

所有配置都支持通过环境变量覆盖，环境变量优先级高于代码中的默认值。

### 1. 系统基本信息 (SYSTEM_CONFIG)

```javascript
{
  name: 'SpringBoot4 后台管理系统',      // 系统名称
  shortName: 'SpringBoot4',              // 系统简称
  version: '1.0.0',                      // 系统版本
  description: '基于 Spring Boot 4.0 和 Vue 3 的后台管理系统',  // 系统描述
  keywords: 'SpringBoot4,后台管理系统,Vue3,Element Plus',  // 关键词
  author: 'SpringBoot4 Team',            // 作者
  copyright: '© 2024 SpringBoot4. All rights reserved.'  // 版权信息
}
```

### 2. Meta 信息配置 (META_CONFIG)

用于设置 HTML 页面的 meta 标签信息，包括：
- 页面标题
- 页面描述
- 关键词
- 作者
- 视口配置
- 主题色
- 移动端配置等

### 3. API 配置 (API_CONFIG)

```javascript
{
  getBaseURL: () => {
    // 开发环境：返回空字符串，使用相对路径，通过 Vite 代理
    // 生产环境：返回环境变量或默认值
  },
  getTimeout: () => {
    // 从环境变量 VITE_API_TIMEOUT 读取，默认 30000
  }
}
```

**环境变量：**
- `VITE_API_BASE_URL` - API 基础地址（生产环境必填，开发环境不需要）
  - 开发环境：使用相对路径，通过 Vite 代理解决跨域，不需要设置
  - 生产环境：设置完整的后端 API 地址（如 `https://api.example.com`）
- `VITE_API_TIMEOUT` - 请求超时时间（毫秒，可选，默认 30000）

**跨域解决方案：**
- 开发环境：使用 Vite 代理（`vite.config.js` 中配置），前端使用相对路径（如 `/admin/auth/login`）
- 生产环境：通过 Nginx 反向代理或设置 CORS，前端使用完整地址或相对路径

### 4. 路由配置 (ROUTER_CONFIG)

```javascript
{
  mode: 'hash',                          // 路由模式：hash 或 history
  base: '/',                             // 基础路径
  defaultPath: '/dashboard',             // 默认跳转路径
  loginPath: '/login',                   // 登录页路径
  notFoundPath: '/404'                   // 404 页面路径
}
```

### 5. 存储配置 (STORAGE_CONFIG)

```javascript
{
  tokenKey: 'token',                     // Token 存储键名
  refreshTokenKey: 'refreshToken',       // 刷新 Token 存储键名
  userInfoKey: 'userInfo',               // 用户信息存储键名
  prefix: 'springboot4_',                // 存储前缀
  type: 'localStorage'                   // 存储类型：localStorage 或 sessionStorage
}
```

### 6. 分页配置 (PAGINATION_CONFIG)

```javascript
{
  defaultPage: 1,                        // 默认页码
  defaultPageSize: 10,                   // 默认每页条数
  pageSizeOptions: [10, 20, 50, 100],   // 每页条数选项
  showSizeChanger: true,                 // 是否显示每页条数选择器
  showQuickJumper: true,                 // 是否显示快速跳转
  showTotal: true                        // 是否显示总数
}
```

### 7. 上传配置 (UPLOAD_CONFIG)

```javascript
{
  action: '/admin/upload',               // 上传接口地址
  maxSize: 10 * 1024 * 1024,            // 最大文件大小（10MB）
  accept: '.jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.xls,.xlsx',  // 允许的文件类型
  multiple: false,                        // 是否支持多文件上传
  showFileList: true                      // 是否显示文件列表
}
```

## 配置优先级

1. **环境变量**（`.env.development` 或 `.env.production`）- 最高优先级
2. **代码默认值**（`src/config/index.js`）- 后备值

环境变量会覆盖代码中的默认配置。

## 使用示例

### 在组件中使用配置

```javascript
import { SYSTEM_CONFIG, API_CONFIG } from '@/config'

// 获取系统名称
console.log(SYSTEM_CONFIG.name)

// 获取 API 地址
console.log(API_CONFIG.getBaseURL())
```

### 在全局使用

配置已挂载到 `window.__SYSTEM_CONFIG__`，可以在任何地方访问：

```javascript
// 在浏览器控制台或任何地方
console.log(window.__SYSTEM_CONFIG__)
```

## 修改配置

### 推荐方式：使用环境变量（.env 文件）

1. **复制模板文件**：复制 `env.example` 为 `.env.development` 或 `.env.production`
2. **修改配置值**：根据实际情况修改环境变量值
3. **重启服务器**：修改后需要重启开发服务器

### 备选方式：修改代码默认值

如果不想使用环境变量，可以直接编辑 `src/config/index.js` 中的默认值。

## 注意事项

1. **环境变量命名**：所有环境变量必须以 `VITE_` 开头才能在 Vite 项目中使用
2. **重启服务器**：修改环境变量后需要重启开发服务器才能生效
3. **版本控制**：`.env` 文件不应提交到版本控制系统，应使用 `env.example` 作为模板
4. **环境区分**：开发环境和生产环境使用不同的 `.env` 文件
   - 开发环境：`.env.development`
   - 生产环境：`.env.production`

