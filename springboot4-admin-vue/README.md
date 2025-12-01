# SpringBoot4 后台管理系统 - Vue 前端

基于 Vue 3 + Element Plus 的现代化后台管理系统前端项目。

> **版本**: v1.0.0  
> **最后更新**: 2024-01-01  
> **维护状态**: 活跃开发中  
> **工具函数**: 100+ 个实用工具函数  
> **组件数量**: 3 个公共组件  
> **自定义指令**: 2 个权限指令

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vue Router 4** - 官方路由管理器
- **Pinia** - 新一代状态管理库
- **Element Plus** - Vue 3 组件库
- **Axios** - HTTP 客户端
- **Vite** - 下一代前端构建工具
- **NProgress** - 页面加载进度条
- **Sass** - CSS 预处理器

## 功能特性

### 核心功能

- ✅ **用户认证**
  - JWT Token 登录
  - Token 自动刷新
  - 登出功能
  - 用户信息获取

- ✅ **用户管理**
  - 用户列表（分页、搜索）
  - 新增/编辑用户
  - 删除用户
  - 用户状态管理（启用/禁用）
  - 分配角色

- ✅ **角色管理**
  - 角色列表（分页、搜索）
  - 新增/编辑角色
  - 删除角色
  - 角色状态管理
  - 分配权限（树形选择）

- ✅ **权限管理**
  - 权限树形展示
  - 新增/编辑权限
  - 删除权限
  - 添加子权限
  - 权限类型（菜单/按钮）
  - 路由和组件配置

- ✅ **字典管理**
  - 字典类型管理（新增、编辑、删除）
  - 字典项管理（新增、编辑、删除）
  - 左右分栏布局（左侧字典类型，右侧字典项）
  - 字典类型搜索
  - 字典项状态管理（启用/禁用）
  - 字典项颜色和CSS类名配置
  - 支持根据字典编码查询字典项

- ✅ **配置管理**
  - 配置列表（分页、搜索、筛选）
  - 新增/编辑配置
  - 删除配置（系统配置不可删除）
  - 快速编辑配置值
  - 配置类型支持（字符串、数字、布尔值、JSON）
  - 配置分组管理
  - 系统配置标识
  - 配置加密标识

- ✅ **日志管理**
  - 操作日志（记录用户操作行为）
  - 访问日志（记录API访问）
  - 错误日志（记录系统错误）
  - 日志查询和筛选
  - 日志详情查看
  - 错误日志处理功能
  - 日志删除功能

- ✅ **Dashboard 首页**
  - 统计数据展示（用户、角色、权限、在线用户）
  - 系统信息展示
  - 快捷操作入口
  - 实时数据更新

- ✅ **个人中心**
  - 个人信息展示和编辑
  - 修改密码
  - 表单验证

### 技术特性

- 🎨 **现代化 UI**
  - Element Plus 组件库
  - 响应式布局
  - 暗色主题支持
  - 动画效果

- 🔒 **权限控制**
  - 路由守卫
  - 按钮级权限控制
  - 角色权限管理

- 📦 **工具函数**
  - 日期时间格式化
  - 防抖和节流
  - 深拷贝
  - 文件操作
  - 验证工具
  - 格式化工具（数字、金额、百分比、文件大小等）
  - 数组工具（去重、分组、分块、交集、差集等）
  - 表格工具（排序、过滤、搜索、导出）
  - 文件上传工具（上传、验证、压缩）
  - DOM 操作工具
  - HTTP 请求工具（GET、POST、PUT、DELETE、上传、下载）
  - Cookie 操作工具
  - 颜色工具（转换、变亮、变暗、随机颜色）
  - 设备检测工具（移动设备、浏览器、操作系统）
  - 字符串工具（转换、截断、转义、填充等）
  - 对象工具（深拷贝、合并、选择、排除、扁平化等）
  - 数字工具（格式化、转换、范围限制、随机数等）
  - 日期工具（格式化、相对时间、日期范围、日期计算等）

- 💾 **存储管理**
  - 带过期时间的本地存储
  - 自动过期清理

- 🧩 **公共组件**
  - PageHeader（页面头部）
  - TablePage（表格页面）
  - Permission（权限控制）
  
- 🎯 **自定义指令**
  - v-permission（权限指令）
  - v-role（角色指令）

## 项目结构

```
springboot4-admin-vue/
├── public/                 # 静态资源
│   └── vite.svg
├── src/
│   ├── api/               # API 接口
│   │   ├── auth.js        # 认证接口
│   │   ├── user.js        # 用户接口
│   │   ├── role.js        # 角色接口
│   │   └── permission.js  # 权限接口
│   ├── assets/            # 资源文件
│   ├── components/         # 公共组件
│   │   ├── PageHeader/    # 页面头部组件
│   │   ├── TablePage/     # 表格页面组件
│   │   └── Permission/    # 权限控制组件
│   ├── directives/        # 自定义指令
│   │   ├── permission.js  # 权限指令
│   │   └── role.js        # 角色指令
│   ├── layouts/           # 布局组件
│   │   └── index.vue      # 主布局（侧边栏+顶部导航）
│   ├── router/            # 路由配置
│   │   └── index.js       # 路由定义和守卫
│   ├── stores/            # 状态管理（Pinia）
│   │   └── user.js        # 用户状态管理
│   ├── styles/            # 样式文件
│   │   └── index.scss     # 全局样式
│   ├── utils/             # 工具函数
│   │   ├── index.js       # 工具函数集合
│   │   ├── request.js     # Axios 请求封装
│   │   ├── storage.js     # 存储工具类
│   │   ├── validate.js    # 表单验证工具
│   │   ├── permission.js  # 权限工具函数
│   │   ├── format.js      # 格式化工具
│   │   ├── constants.js   # 常量定义
│   │   ├── export.js      # 导出工具
│   │   ├── upload.js      # 文件上传工具
│   │   ├── table.js       # 表格工具
│   │   ├── dom.js         # DOM 操作工具
│   │   ├── array.js       # 数组工具
│   │   ├── http.js        # HTTP 请求工具
│   │   ├── cookie.js      # Cookie 操作工具
│   │   ├── color.js       # 颜色工具
│   │   ├── device.js      # 设备检测工具
│   │   ├── string.js      # 字符串工具
│   │   ├── object.js      # 对象工具
│   │   ├── number.js      # 数字工具
│   │   └── date.js        # 日期工具
│   ├── views/             # 页面组件
│   │   ├── dashboard/     # 首页
│   │   │   └── index.vue
│   │   ├── login/         # 登录页
│   │   │   └── index.vue
│   │   ├── profile/       # 个人中心
│   │   │   └── index.vue
│   │   └── system/        # 系统管理
│   │       ├── user/       # 用户管理
│   │       │   └── index.vue
│   │       ├── role/       # 角色管理
│   │       │   └── index.vue
│   │       └── permission/ # 权限管理
│   │           └── index.vue
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── .eslintrc.cjs          # ESLint 配置
├── .gitignore             # Git 忽略文件
├── index.html             # HTML 模板
├── package.json           # 项目配置
├── vite.config.js         # Vite 配置
└── README.md              # 项目说明

**注意**：工具函数详细说明请参考 [src/utils/README.md](src/utils/README.md)
```

## 快速开始

### 环境要求

- Node.js >= 16.0.0
- npm >= 7.0.0 或 yarn >= 1.22.0 或 pnpm >= 7.0.0

### 安装依赖

```bash
# 使用 npm
npm install

# 使用 yarn
yarn install

# 使用 pnpm
pnpm install
```

### 启动开发服务器

```bash
# 使用 npm
npm run dev

# 使用 yarn
yarn dev

# 使用 pnpm
pnpm dev
```

访问 http://localhost:3000

### 构建生产版本

```bash
# 使用 npm
npm run build

# 使用 yarn
yarn build

# 使用 pnpm
pnpm build
```

构建产物将输出到 `dist` 目录。

### 预览生产构建

```bash
# 使用 npm
npm run preview

# 使用 yarn
yarn preview

# 使用 pnpm
pnpm preview
```

## 后端接口

### 基础配置

- **开发环境**：通过 Vite 代理到后端（`vite.config.js` 中配置）
- **生产环境**：通过环境变量 `VITE_API_BASE_URL` 配置
- **默认后端地址**：`http://localhost:8081`

### 代理配置

开发环境的代理配置在 `vite.config.js` 中：

```javascript
server: {
  proxy: {
    '/admin': {
      target: 'http://localhost:8081',
      changeOrigin: true
    }
  }
}
```

所有以 `/admin` 开头的请求会自动代理到 `http://localhost:8081`。

### 主要接口

#### 认证接口

- `POST /admin/auth/login` - 登录
- `POST /admin/auth/refresh` - 刷新 Token
- `POST /admin/auth/logout` - 登出
- `GET /admin/auth/me` - 获取当前用户信息

#### 用户管理接口

- `GET /admin/system/users` - 获取用户列表
- `GET /admin/system/users/:id` - 获取用户详情
- `POST /admin/system/users` - 创建用户
- `PUT /admin/system/users/:id` - 更新用户
- `DELETE /admin/system/users/:id` - 删除用户
- `PUT /admin/system/users/:id/roles` - 分配角色

#### 角色管理接口

- `GET /admin/system/roles` - 获取角色列表
- `GET /admin/system/roles/:id` - 获取角色详情
- `POST /admin/system/roles` - 创建角色
- `PUT /admin/system/roles/:id` - 更新角色
- `DELETE /admin/system/roles/:id` - 删除角色
- `PUT /admin/system/roles/:id/permissions` - 分配权限

#### 权限管理接口

- `GET /admin/system/permissions` - 获取权限列表
- `GET /admin/system/permissions/tree` - 获取权限树
- `GET /admin/system/permissions/:id` - 获取权限详情
- `POST /admin/system/permissions` - 创建权限
- `PUT /admin/system/permissions/:id` - 更新权限
- `DELETE /admin/system/permissions/:id` - 删除权限

#### 字典管理接口

- `GET /api/system/dicts` - 获取字典类型列表
- `GET /api/system/dicts/enabled` - 获取启用的字典类型列表
- `GET /api/system/dicts/:id` - 获取字典类型详情
- `GET /api/system/dicts/code/:code` - 根据编码获取字典类型
- `POST /api/system/dicts` - 创建字典类型
- `PUT /api/system/dicts/:id` - 更新字典类型
- `DELETE /api/system/dicts/:id` - 删除字典类型

#### 字典项管理接口

- `GET /api/system/dict-items` - 获取字典项列表
- `GET /api/system/dict-items/dict-code/:dictCode` - 根据字典编码获取字典项列表
- `GET /api/system/dict-items/dict-code/:dictCode/enabled` - 根据字典编码获取启用的字典项列表（公开接口）
- `GET /api/system/dict-items/dict-id/:dictId` - 根据字典ID获取字典项列表
- `GET /api/system/dict-items/:id` - 获取字典项详情
- `POST /api/system/dict-items` - 创建字典项
- `PUT /api/system/dict-items/:id` - 更新字典项
- `DELETE /api/system/dict-items/:id` - 删除字典项

#### 配置管理接口

- `GET /api/system/configs` - 获取配置列表
- `GET /api/system/configs/:id` - 获取配置详情
- `GET /api/system/configs/key/:configKey` - 根据配置键获取配置
- `GET /api/system/configs/value/:configKey` - 根据配置键获取配置值（公开接口）
- `GET /api/system/configs/group/:configGroup` - 根据配置分组获取配置列表
- `POST /api/system/configs` - 创建配置
- `PUT /api/system/configs/:id` - 更新配置
- `PUT /api/system/configs/key/:configKey` - 根据配置键更新配置值
- `DELETE /api/system/configs/:id` - 删除配置（系统配置不可删除）

#### 日志管理接口

- `GET /api/system/operate-logs` - 获取操作日志列表
- `GET /api/system/operate-logs/:id` - 获取操作日志详情
- `DELETE /api/system/operate-logs/:id` - 删除操作日志

- `GET /api/system/access-logs` - 获取访问日志列表
- `GET /api/system/access-logs/:id` - 获取访问日志详情
- `DELETE /api/system/access-logs/:id` - 删除访问日志

- `GET /api/system/error-logs` - 获取错误日志列表
- `GET /api/system/error-logs/:id` - 获取错误日志详情
- `PUT /api/system/error-logs/:id/handle` - 处理错误日志
- `DELETE /api/system/error-logs/:id` - 删除错误日志

## 环境变量

创建 `.env.development` 和 `.env.production` 文件配置不同环境：

```env
# 开发环境
VITE_API_BASE_URL=http://localhost:8081

# 生产环境
VITE_API_BASE_URL=https://api.example.com
```

## 默认账号

- **用户名**: `admin`
- **密码**: `admin123`

## 工具函数使用

### 日期时间格式化

```javascript
import { formatDateTime, formatDate, formatTime } from '@/utils'

// 格式化日期时间
formatDateTime(new Date()) // '2024-01-01 12:00:00'
formatDate(new Date())     // '2024-01-01'
formatTime(new Date())     // '12:00:00'
```

### 防抖和节流

```javascript
import { debounce, throttle } from '@/utils'

// 防抖
const handleSearch = debounce(() => {
  // 搜索逻辑
}, 300)

// 节流
const handleScroll = throttle(() => {
  // 滚动逻辑
}, 100)
```

### 验证工具

```javascript
import { validateEmail, validatePhone } from '@/utils'

validateEmail('test@example.com') // true
validatePhone('13800138000')      // true
```

### 存储工具

```javascript
import storage from '@/utils/storage'

// 设置存储（带过期时间，单位：秒）
storage.set('key', 'value', 3600) // 1小时后过期

// 获取存储
const value = storage.get('key')

// 移除存储
storage.remove('key')

// 清空所有存储
storage.clear()
```

### 验证工具

```javascript
import { 
  validateUsername, 
  validatePasswordStrength, 
  validateEmail, 
  validatePhone 
} from '@/utils/validate'

validateUsername('admin123')  // true
validatePasswordStrength('password123')  // { valid: true, strength: 'medium', message: '...' }
validateEmail('test@example.com')  // true
validatePhone('13800138000')  // true
```

### 格式化工具

```javascript
import { 
  formatNumber, 
  formatCurrency, 
  formatPercent, 
  formatFileSize,
  formatRelativeTime 
} from '@/utils/format'

formatNumber(1234567.89)  // '1,234,567'
formatCurrency(1234.56)  // '¥1,234.56'
formatPercent(0.1234)  // '12.34%'
formatFileSize(1024 * 1024)  // '1.00 MB'
formatRelativeTime(new Date(Date.now() - 60000))  // '1分钟前'
```

### 数组工具

```javascript
import { 
  uniqueArray, 
  groupBy, 
  chunkArray, 
  sumArray,
  averageArray 
} from '@/utils/array'

uniqueArray([1, 2, 2, 3])  // [1, 2, 3]
groupBy(users, 'status')  // { 1: [...], 0: [...] }
chunkArray([1, 2, 3, 4, 5], 2)  // [[1, 2], [3, 4], [5]]
sumArray([1, 2, 3, 4])  // 10
averageArray([1, 2, 3, 4])  // 2.5
```

### 表格工具

```javascript
import { 
  sortTableData, 
  filterTableData, 
  searchTableData,
  exportTableData 
} from '@/utils/table'

// 排序
const sorted = sortTableData(data, 'username', 'asc')

// 过滤
const filtered = filterTableData(data, { status: 1, username: 'admin' })

// 搜索
const searched = searchTableData(data, 'keyword', ['username', 'email'])

// 导出
exportTableData(data, columns, 'users.csv', 'csv')
```

### 文件上传工具

```javascript
import { 
  uploadFile, 
  validateFileType, 
  validateFileSize,
  compressImage,
  previewImage 
} from '@/utils/upload'

// 上传文件（支持进度回调）
uploadFile(file, '/api/upload', {
  onProgress: (percent) => console.log(`上传进度: ${percent}%`),
  headers: { 'Authorization': 'Bearer token' },
  fieldName: 'file',
  data: { folder: 'images' }
}).then(response => {
  console.log('上传成功:', response)
}).catch(error => {
  console.error('上传失败:', error)
})

// 验证文件类型
if (validateFileType(file, ['image/jpeg', 'image/png'])) {
  // 文件类型正确
}

// 验证文件大小（5MB）
if (validateFileSize(file, 5 * 1024 * 1024)) {
  // 文件大小符合要求
}

// 预览图片
const imageUrl = await previewImage(file)

// 压缩图片
const compressed = await compressImage(file, {
  maxWidth: 1920,
  maxHeight: 1080,
  quality: 0.8,
  mimeType: 'image/jpeg'
})
```

### 导出工具

```javascript
import { exportToCSV, exportToJSON, exportToExcel } from '@/utils/export'

// 导出为 CSV
const columns = [
  { key: 'username', label: '用户名' },
  { key: 'email', label: '邮箱' }
]
exportToCSV(data, columns, 'users.csv')

// 导出为 JSON
exportToJSON(data, 'users.json')

// 导出为 Excel（需要安装 xlsx 库）
await exportToExcel(data, columns, 'users.xlsx')
```

### DOM 工具

```javascript
import { 
  scrollToElement, 
  scrollToTop,
  getElementPosition,
  isElementInViewport 
} from '@/utils/dom'

scrollToElement('#target')
scrollToTop({ behavior: 'smooth' })
const pos = getElementPosition(element)
const inView = isElementInViewport(element)
```

### HTTP 请求工具

```javascript
import { get, post, put, del, upload, download } from '@/utils/http'

// GET 请求
const data = await get('/api/users', { page: 1, size: 10 })

// POST 请求
const result = await post('/api/users', { username: 'admin', password: '123456' })

// PUT 请求
await put('/api/users/1', { username: 'admin' })

// DELETE 请求
await del('/api/users/1')

// 文件上传
const formData = new FormData()
formData.append('file', file)
await upload('/api/upload', formData)

// 文件下载
await download('/api/download/file.pdf', 'file.pdf')
```

### Cookie 工具

```javascript
import { setCookie, getCookie, removeCookie, hasCookie } from '@/utils/cookie'

// 设置 Cookie（7天过期）
setCookie('token', 'abc123', { expires: 7 * 24 * 60 * 60 })

// 获取 Cookie
const token = getCookie('token')

// 删除 Cookie
removeCookie('token')

// 检查 Cookie 是否存在
if (hasCookie('token')) {
  // Cookie 存在
}
```

### 颜色工具

```javascript
import { 
  hexToRgb, 
  rgbToHex, 
  lightenColor, 
  darkenColor,
  randomColor,
  isDarkColor 
} from '@/utils/color'

// 十六进制转 RGB
const rgb = hexToRgb('#FF0000')  // { r: 255, g: 0, b: 0 }

// RGB 转十六进制
const hex = rgbToHex(255, 0, 0)  // '#ff0000'

// 颜色变亮（20%）
const lighter = lightenColor('#FF0000', 20)

// 颜色变暗（20%）
const darker = darkenColor('#FF0000', 20)

// 生成随机颜色
const color = randomColor()

// 判断是否为深色
if (isDarkColor('#FF0000')) {
  // 是深色
}
```

### 设备检测工具

```javascript
import { 
  isMobile, 
  isIOS, 
  isAndroid,
  getBrowser,
  getOS,
  isTouchDevice,
  getScreenWidth 
} from '@/utils/device'

// 检测设备类型
if (isMobile()) {
  // 移动设备
}

if (isIOS()) {
  // iOS 设备
}

// 获取浏览器类型
const browser = getBrowser()  // 'Chrome' | 'Firefox' | 'Safari' | ...

// 获取操作系统
const os = getOS()  // 'iOS' | 'Android' | 'Windows' | ...

// 检测是否为触摸设备
if (isTouchDevice()) {
  // 触摸设备
}

// 获取屏幕宽度
const width = getScreenWidth()
```

## 公共组件使用

### PageHeader 组件

```vue
<template>
  <PageHeader title="用户管理" description="管理系统用户信息">
    <template #extra>
      <el-button type="primary">新增用户</el-button>
    </template>
  </PageHeader>
</template>
```

### TablePage 组件

```vue
<template>
  <TablePage
    title="用户列表"
    :loading="loading"
    :table-data="tableData"
    :search-form="searchForm"
    @search="handleSearch"
    @reset="handleReset"
    @size-change="handleSizeChange"
    @page-change="handlePageChange"
  >
    <template #search-form>
      <el-form-item label="用户名">
        <el-input v-model="searchForm.username" />
      </el-form-item>
    </template>
    
    <template #toolbar>
      <el-button type="primary">新增</el-button>
    </template>
    
    <el-table-column prop="username" label="用户名" />
    <el-table-column prop="nickname" label="昵称" />
  </TablePage>
</template>
```

### Permission 组件

```vue
<template>
  <!-- 需要单个权限 -->
  <Permission permission="system:user:add">
    <el-button type="primary">新增用户</el-button>
  </Permission>
  
  <!-- 需要多个权限（OR 逻辑） -->
  <Permission permission="['system:user:add', 'system:user:edit']">
    <el-button type="primary">新增/编辑</el-button>
  </Permission>
  
  <!-- 需要所有权限（AND 逻辑） -->
  <Permission permission="['system:user:edit', 'system:user:admin']" :require-all="true">
    <el-button type="primary">高级编辑</el-button>
  </Permission>
</template>
```

## 路由配置

路由配置位于 `src/router/index.js`，支持：

- 路由守卫（登录验证）
- 权限控制
- 页面标题自动设置
- 进度条显示

## 状态管理

使用 Pinia 进行状态管理，当前包含：

- **user store** (`src/stores/user.js`)
  - 用户信息管理
  - Token 管理（token、refreshToken）
  - 登录/登出
  - 用户信息获取
  - 用户信息初始化（从 localStorage 恢复）

### Store 使用示例

```javascript
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 获取用户信息
const username = userStore.username
const userId = userStore.userId
const isLoggedIn = userStore.isLoggedIn

// 登录
await userStore.login({ username: 'admin', password: '123456' })

// 登出
await userStore.logout()

// 获取用户信息
await userStore.fetchUserInfo()
```

## 代码规范

项目使用 ESLint 进行代码检查，运行以下命令进行代码检查：

```bash
npm run lint
```

## 浏览器支持

- ✅ Chrome (最新版本)
- ✅ Firefox (最新版本)
- ✅ Safari (最新版本)
- ✅ Edge (最新版本)

**注意**：不支持 IE 浏览器

## 开发规范

### 命名规范

- 组件名：PascalCase（如：`UserManagement.vue`）
- 文件名：kebab-case（如：`user-management.vue`）
- 变量名：camelCase（如：`userName`）
- 常量名：UPPER_SNAKE_CASE（如：`API_BASE_URL`）

### 代码组织

- 按功能模块组织代码
- 公共组件放在 `components` 目录
- 工具函数放在 `utils` 目录
- API 接口放在 `api` 目录

## 常见问题

### 1. 接口请求失败

检查后端服务是否启动，以及 `vite.config.js` 中的代理配置是否正确。

### 2. Token 过期

Token 过期后会自动跳转到登录页，重新登录即可。

### 3. 权限不足

检查用户角色和权限配置，确保已分配相应的权限。

## 自定义指令

### v-permission

权限指令，根据用户权限控制元素显示。

```vue
<el-button v-permission="'system:user:add'">新增</el-button>
<el-button v-permission="['system:user:add', 'system:user:edit']">新增/编辑</el-button>
```

### v-role

角色指令，根据用户角色控制元素显示。

```vue
<el-button v-role="'admin'">管理员操作</el-button>
<el-button v-role="['admin', 'manager']">管理员/经理操作</el-button>
```

## 更新日志

### v1.0.0 (2024-01-01)

- ✅ 初始版本发布
- ✅ 用户认证功能
- ✅ 用户、角色、权限管理
- ✅ Dashboard 首页
- ✅ 个人中心
- ✅ 工具函数和公共组件
- ✅ 权限指令和组件
- ✅ 表单验证工具
- ✅ 格式化工具

## 开发规范

### 代码组织

- **API 接口**：按模块分类，放在 `src/api/` 目录
- **页面组件**：按功能模块组织，放在 `src/views/` 目录
- **公共组件**：可复用的组件放在 `src/components/` 目录
- **工具函数**：按功能分类，放在 `src/utils/` 目录
- **状态管理**：使用 Pinia，按模块组织 store

### 命名规范

- **组件名**：PascalCase（如：`UserManagement.vue`）
- **文件名**：kebab-case（如：`user-management.vue`）
- **变量名**：camelCase（如：`userName`）
- **常量名**：UPPER_SNAKE_CASE（如：`API_BASE_URL`）
- **函数名**：camelCase（如：`getUserList`）

### 代码风格

- 使用 ESLint 进行代码检查
- 使用 Prettier 进行代码格式化（可选）
- 遵循 Vue 3 组合式 API 最佳实践
- 使用 TypeScript 类型注解（可选）

## 性能优化建议

### 1. 路由懒加载

所有路由组件都使用懒加载：
```javascript
component: () => import('@/views/user/index.vue')
```

### 2. 组件懒加载

对于大型组件，使用异步组件：
```vue
const HeavyComponent = defineAsyncComponent(() => import('./HeavyComponent.vue'))
```

### 3. 图片优化

- 使用 WebP 格式
- 使用图片压缩工具
- 使用 CDN 加速

### 4. 代码分割

- 按路由分割代码
- 按功能模块分割代码
- 使用动态 import

### 5. 缓存策略

- 使用 HTTP 缓存
- 使用浏览器缓存
- 使用 Redis 缓存（后端）

## 部署说明

### 开发环境

```bash
npm run dev
```

访问 http://localhost:3000

### 生产环境

```bash
# 构建
npm run build

# 预览构建结果
npm run preview
```

构建产物在 `dist` 目录，可以部署到：
- Nginx
- Apache
- CDN
- 静态文件服务器

### Nginx 配置示例

```nginx
server {
    listen 80;
    server_name example.com;
    root /path/to/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /admin {
        proxy_pass http://localhost:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 贡献指南

欢迎提交 Issue 和 Pull Request！

### 提交规范

- 使用清晰的提交信息
- 一个提交只做一件事
- 提交前运行 `npm run lint` 检查代码

### 代码审查

- 确保代码符合项目规范
- 确保功能正常工作
- 确保文档已更新

## 许可证

MIT License

## 联系方式

如有问题，请提交 Issue 或联系项目维护者。

## 致谢

感谢以下开源项目：

- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [Vite](https://vitejs.dev/)
- [Pinia](https://pinia.vuejs.org/)
- [Axios](https://axios-http.com/)
