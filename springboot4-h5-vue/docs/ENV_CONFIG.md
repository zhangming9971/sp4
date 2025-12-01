# 环境变量配置说明

本文档详细说明H5项目中的所有环境变量配置项。

## 配置文件

项目支持以下环境变量文件：

- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置
- `.env.example` - 配置模板（不包含敏感信息）

## 配置项说明

### API相关配置

#### VITE_API_BASE_URL
- **说明**: API基础地址
- **类型**: String
- **默认值**: `http://localhost:8080`
- **开发环境**: `http://localhost:8080` 或空字符串（使用Vite代理）
- **生产环境**: 实际的后端API地址，如 `https://api.example.com`
- **示例**:
  ```env
  VITE_API_BASE_URL=http://localhost:8080
  ```

#### VITE_API_TIMEOUT
- **说明**: API请求超时时间（毫秒）
- **类型**: Number
- **默认值**: `30000` (30秒)
- **示例**:
  ```env
  VITE_API_TIMEOUT=30000
  ```

#### VITE_API_RETRY_COUNT
- **说明**: 请求失败时的重试次数
- **类型**: Number
- **默认值**: `0` (不重试)
- **示例**:
  ```env
  VITE_API_RETRY_COUNT=3
  ```

#### VITE_API_RETRY_DELAY
- **说明**: 重试延迟时间（毫秒）
- **类型**: Number
- **默认值**: `1000` (1秒)
- **示例**:
  ```env
  VITE_API_RETRY_DELAY=1000
  ```

### 系统相关配置

#### VITE_APP_TITLE
- **说明**: 应用标题
- **类型**: String
- **默认值**: `H5应用`
- **示例**:
  ```env
  VITE_APP_TITLE=我的H5应用
  ```

#### VITE_APP_VERSION
- **说明**: 应用版本号
- **类型**: String
- **默认值**: `1.0.0`
- **示例**:
  ```env
  VITE_APP_VERSION=1.0.0
  ```

#### VITE_APP_DESCRIPTION
- **说明**: 应用描述
- **类型**: String
- **默认值**: `基于Vue3的H5应用`
- **示例**:
  ```env
  VITE_APP_DESCRIPTION=基于Vue3的H5应用
  ```

#### VITE_APP_LOGO
- **说明**: 应用Logo URL（默认Logo，如果后端未配置）
- **类型**: String
- **默认值**: 空
- **示例**:
  ```env
  VITE_APP_LOGO=/logo.png
  ```

### 功能开关配置

#### VITE_ENABLE_MOCK
- **说明**: 是否启用Mock数据
- **类型**: Boolean
- **默认值**: `false`
- **可选值**: `true` | `false`
- **示例**:
  ```env
  VITE_ENABLE_MOCK=false
  ```

#### VITE_ENABLE_DEBUG
- **说明**: 是否启用调试模式
- **类型**: Boolean
- **默认值**: 开发环境 `true`，生产环境 `false`
- **可选值**: `true` | `false`
- **示例**:
  ```env
  VITE_ENABLE_DEBUG=true
  ```

#### VITE_ENABLE_CONSOLE
- **说明**: 是否启用控制台日志
- **类型**: Boolean
- **默认值**: 开发环境 `true`，生产环境 `false`
- **可选值**: `true` | `false`
- **示例**:
  ```env
  VITE_ENABLE_CONSOLE=true
  ```

#### VITE_ENABLE_ANALYTICS
- **说明**: 是否启用数据分析（如Google Analytics等）
- **类型**: Boolean
- **默认值**: `false`
- **可选值**: `true` | `false`
- **示例**:
  ```env
  VITE_ENABLE_ANALYTICS=false
  ```

### 缓存相关配置

#### VITE_CACHE_ENABLED
- **说明**: 是否启用缓存
- **类型**: Boolean
- **默认值**: `true`
- **可选值**: `true` | `false`
- **示例**:
  ```env
  VITE_CACHE_ENABLED=true
  ```

#### VITE_CACHE_EXPIRE
- **说明**: 缓存过期时间（秒）
- **类型**: Number
- **默认值**: `3600` (1小时)
- **示例**:
  ```env
  VITE_CACHE_EXPIRE=3600
  ```

#### VITE_CACHE_MAX_SIZE
- **说明**: 缓存最大大小（MB）
- **类型**: Number
- **默认值**: `10` (10MB)
- **示例**:
  ```env
  VITE_CACHE_MAX_SIZE=10
  ```

### 国际化配置

#### VITE_DEFAULT_LOCALE
- **说明**: 默认语言
- **类型**: String
- **默认值**: `zh-CN`
- **可选值**: `zh-CN` | `en-US`
- **示例**:
  ```env
  VITE_DEFAULT_LOCALE=zh-CN
  ```

#### VITE_SUPPORTED_LOCALES
- **说明**: 支持的语言列表（逗号分隔）
- **类型**: String
- **默认值**: `zh-CN,en-US`
- **示例**:
  ```env
  VITE_SUPPORTED_LOCALES=zh-CN,en-US
  ```

## 配置示例

### 开发环境 (.env.development)

```env
# API配置
VITE_API_BASE_URL=http://localhost:8080
VITE_API_TIMEOUT=30000
VITE_API_RETRY_COUNT=0
VITE_API_RETRY_DELAY=1000

# 系统配置
VITE_APP_TITLE=H5应用（开发）
VITE_APP_VERSION=1.0.0
VITE_APP_DESCRIPTION=基于Vue3的H5应用
VITE_APP_LOGO=

# 功能开关
VITE_ENABLE_MOCK=false
VITE_ENABLE_DEBUG=true
VITE_ENABLE_CONSOLE=true
VITE_ENABLE_ANALYTICS=false

# 缓存配置
VITE_CACHE_ENABLED=true
VITE_CACHE_EXPIRE=3600
VITE_CACHE_MAX_SIZE=10

# 国际化配置
VITE_DEFAULT_LOCALE=zh-CN
VITE_SUPPORTED_LOCALES=zh-CN,en-US
```

### 生产环境 (.env.production)

```env
# API配置
VITE_API_BASE_URL=https://api.example.com
VITE_API_TIMEOUT=30000
VITE_API_RETRY_COUNT=3
VITE_API_RETRY_DELAY=1000

# 系统配置
VITE_APP_TITLE=H5应用
VITE_APP_VERSION=1.0.0
VITE_APP_DESCRIPTION=基于Vue3的H5应用
VITE_APP_LOGO=

# 功能开关
VITE_ENABLE_MOCK=false
VITE_ENABLE_DEBUG=false
VITE_ENABLE_CONSOLE=false
VITE_ENABLE_ANALYTICS=true

# 缓存配置
VITE_CACHE_ENABLED=true
VITE_CACHE_EXPIRE=7200
VITE_CACHE_MAX_SIZE=20

# 国际化配置
VITE_DEFAULT_LOCALE=zh-CN
VITE_SUPPORTED_LOCALES=zh-CN,en-US
```

## 使用说明

1. **复制配置模板**:
   ```bash
   cp .env.example .env.development
   cp .env.example .env.production
   ```

2. **修改配置值**:
   根据实际环境修改配置值

3. **读取配置**:
   在代码中使用 `import.meta.env.VITE_XXX` 读取配置

4. **注意事项**:
   - 所有环境变量必须以 `VITE_` 开头
   - 修改配置后需要重启开发服务器
   - 不要将包含敏感信息的配置文件提交到版本控制

## 常见问题

### Q: 为什么修改了.env文件但配置没有生效？
A: 修改.env文件后需要重启开发服务器（`npm run dev`）

### Q: 如何在代码中读取环境变量？
A: 使用 `import.meta.env.VITE_XXX` 读取，例如：
```javascript
const apiBaseURL = import.meta.env.VITE_API_BASE_URL
```

### Q: 生产环境如何配置？
A: 创建 `.env.production` 文件，配置生产环境的值，构建时会自动使用该配置

### Q: 可以添加自定义环境变量吗？
A: 可以，但必须以 `VITE_` 开头，否则Vite不会暴露给客户端代码

