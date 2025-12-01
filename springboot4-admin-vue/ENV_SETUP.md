# 环境变量配置说明

## 快速开始

### 1. 创建环境变量文件

Vite 会自动加载以下格式的环境变量文件：

- `.env` - 所有环境共享
- `.env.local` - 所有环境共享（本地，会被 git 忽略）
- `.env.development` - 开发环境（运行 `npm run dev` 时）
- `.env.development.local` - 开发环境（本地，会被 git 忽略）
- `.env.production` - 生产环境（运行 `npm run build` 时）
- `.env.production.local` - 生产环境（本地，会被 git 忽略）

**重要：文件名必须以 `.env` 开头，不能是 `env`！**

### 2. 复制模板文件

```bash
# 在项目根目录执行
cp env.example .env.development
cp env.example .env.production
```

### 3. 修改配置值

编辑 `.env.development` 和 `.env.production` 文件，根据实际情况修改配置：

```bash
# .env.development（开发环境）
VITE_API_BASE_URL=http://localhost:8081
VITE_SYSTEM_NAME=SpringBoot4 后台管理系统
```

```bash
# .env.production（生产环境）
VITE_API_BASE_URL=http://localhost:8080
VITE_SYSTEM_NAME=SpringBoot4 后台管理系统
```

### 4. 启动项目

```bash
# 开发环境（自动加载 .env.development）
npm run dev

# 生产环境构建（自动加载 .env.production）
npm run build
```

## 环境变量说明

### 必填配置

- `VITE_API_BASE_URL` - API 基础地址

### 可选配置

- `VITE_API_TIMEOUT` - API 请求超时时间（毫秒，默认 30000）
- `VITE_SYSTEM_NAME` - 系统名称
- `VITE_SYSTEM_SHORT_NAME` - 系统简称
- `VITE_SYSTEM_VERSION` - 系统版本
- `VITE_SYSTEM_DESCRIPTION` - 系统描述
- `VITE_SYSTEM_KEYWORDS` - 系统关键词
- `VITE_SYSTEM_AUTHOR` - 系统作者
- `VITE_SYSTEM_COPYRIGHT` - 系统版权信息

## 注意事项

1. **文件名格式**：必须是 `.env.development` 或 `.env.production`（注意点号）
2. **变量前缀**：所有环境变量必须以 `VITE_` 开头
3. **重启服务器**：修改环境变量后需要重启开发服务器
4. **版本控制**：`.env` 文件不应提交到 git，`.env.local` 会自动被忽略
5. **优先级**：`.env.[mode].local` > `.env.[mode]` > `.env.local` > `.env`

## 验证配置

启动项目后，可以在浏览器控制台查看配置：

```javascript
// 在浏览器控制台执行
console.log(import.meta.env.VITE_API_BASE_URL)
console.log(window.__SYSTEM_CONFIG__)
```

## 常见问题

### Q: 为什么修改了 .env 文件但配置没有生效？

A: 请检查：
1. 文件名是否正确（必须是 `.env.development` 或 `.env.production`）
2. 变量名是否以 `VITE_` 开头
3. 是否重启了开发服务器
4. 是否使用了正确的启动命令（`npm run dev` 加载开发环境，`npm run build` 加载生产环境）

### Q: 如何在不同环境使用不同的 API 地址？

A: 创建两个文件：
- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置

分别设置不同的 `VITE_API_BASE_URL` 值即可。

### Q: 可以在代码中直接使用环境变量吗？

A: 可以，但只能使用以 `VITE_` 开头的变量：

```javascript
// ✅ 正确
const apiUrl = import.meta.env.VITE_API_BASE_URL

// ❌ 错误（不会暴露给客户端）
const secret = import.meta.env.SECRET_KEY
```

