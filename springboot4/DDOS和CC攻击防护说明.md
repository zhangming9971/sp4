# DDOS和CC攻击防护说明

## 一、防护功能概述

本项目实现了多层次的DDOS和CC攻击防护机制，包括：

1. **全局IP限流拦截器** - 防止DDOS攻击（配置化）
2. **注解式接口限流** - 防止CC攻击（支持配置默认值）
3. **登录/注册接口特殊限流** - 防止暴力破解（配置化）

**重要特性**：
- ✅ **配置化**：所有限流参数都可通过配置文件调整，无需修改代码
- ✅ **灵活**：注解可以覆盖配置，也可以使用配置默认值
- ✅ **动态**：修改配置后重启应用即可生效

## 二、实现的功能

### 1. 限流注解 @RateLimit

**位置**: `springboot4-framework/src/main/java/org/co/framework/annotation/RateLimit.java`

**功能**: 提供声明式的接口限流，支持多种限流类型

**使用示例**:
```java
@PostMapping("/login")
@RateLimit(limit = 5, window = 60, type = RateLimit.LimitType.IP, message = "登录请求过于频繁，请稍后再试")
public BaseResponse<LoginResponse> login(@RequestBody LoginRequest request) {
    // ...
}
```

**参数说明**:
- `limit`: 时间窗口内允许的最大请求数
- `window`: 时间窗口（秒）
- `type`: 限流类型
  - `IP`: 根据IP限流
  - `USER`: 根据用户ID限流
  - `IP_USER`: 根据IP+用户ID限流
  - `GLOBAL`: 全局限流
- `key`: 自定义限流key（支持SpEL表达式）
- `message`: 限流时的提示信息

### 2. 限流切面 RateLimitAspect

**位置**: `springboot4-framework/src/main/java/org/co/framework/aspect/RateLimitAspect.java`

**功能**: 拦截带有@RateLimit注解的方法，执行限流检查

**特点**:
- 优先级最高（@Order(1)），在其他切面之前执行
- 自动构建限流key
- 限流触发时抛出BusinessException异常

### 3. IP限流拦截器 RateLimitInterceptor

**位置**: `springboot4-framework/src/main/java/org/co/framework/interceptor/RateLimitInterceptor.java`

**功能**: 全局IP限流，防止DDOS攻击

**限流规则**（从配置文件读取）:
- **全局IP限流**: 每个IP在时间窗口内最多N个请求（默认100/60秒）
- **登录接口限流**: 每个IP在时间窗口内最多N次登录尝试（默认5/60秒）
- **注册接口限流**: 每个IP在时间窗口内最多N次注册尝试（默认3/60秒）

**特点**:
- ✅ **配置化**: 所有限流参数都从配置文件读取
- ✅ **灵活**: 支持配置多个登录/注册接口路径
- ✅ **自动跳过**: 自动跳过静态资源
- ✅ **特殊处理**: 登录/注册接口使用更严格的限流
- ✅ **统一响应**: 限流触发时返回429状态码和配置的提示信息

### 4. 限流工具类 RateLimitUtil

**位置**: `springboot4-framework/src/main/java/org/co/framework/util/RateLimitUtil.java`

**功能**: 基于Redis实现分布式限流

**算法**: 滑动窗口算法
- 使用Redis的INCR实现计数器
- 自动设置过期时间
- 支持分布式环境

### 5. Redis工具类增强

**位置**: `springboot4-framework/src/main/java/org/co/framework/util/RedisUtil.java`

**新增方法**:
- `incr(String key)`: 递增操作
- `incr(String key, long timeout)`: 递增并设置过期时间
- `getLong(String key)`: 获取Long类型值

## 三、已应用的限流

### 1. 登录接口（通过拦截器配置）

**后台登录**: `/admin/auth/login`
- 限流: 从配置文件 `rate-limit.login` 读取（默认5次/60秒）
- 注解: `@RateLimit(limit = 5, window = 60, type = RateLimit.LimitType.IP)` （双重保护）

**H5登录**: `/api/h5/auth/login`
- 限流: 从配置文件 `rate-limit.login` 读取（默认5次/60秒）
- 注解: `@RateLimit(limit = 5, window = 60, type = RateLimit.LimitType.IP)` （双重保护）

**配置方式**: 在 `application.yml` 中配置 `rate-limit.login.paths` 指定登录接口路径

### 2. 注册接口（通过拦截器配置）

**H5注册**: `/api/h5/user/register`
- 限流: 从配置文件 `rate-limit.register` 读取（默认3次/60秒）
- 注解: `@RateLimit(limit = 3, window = 60, type = RateLimit.LimitType.IP)` （双重保护）

**配置方式**: 在 `application.yml` 中配置 `rate-limit.register.paths` 指定注册接口路径

### 3. 全局IP限流（通过拦截器配置）

**所有接口**: 通过`RateLimitInterceptor`实现
- 限流: 从配置文件 `rate-limit.global-ip` 读取（默认100次/60秒）
- 登录/注册接口除外（使用更严格的限流）

**配置方式**: 在 `application.yml` 中配置 `rate-limit.global-ip` 参数

## 四、使用方法

### 1. 在Controller方法上添加限流注解

**方式一：使用配置默认值**
```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @GetMapping("/list")
    @RateLimit(type = RateLimit.LimitType.IP)
    // limit=0, window=0, message="" 时，会从配置文件读取默认值
    public BaseResponse<List<User>> getUserList() {
        // ...
    }
}
```

**方式二：覆盖配置值**
```java
@PostMapping("/update")
@RateLimit(limit = 10, window = 60, type = RateLimit.LimitType.USER)
// 注解中的值会覆盖配置文件的默认值
public BaseResponse<Void> updateUser(@RequestBody User user) {
    // ...
}
```

**方式三：混合使用**
```java
@PostMapping("/submit")
@RateLimit(limit = 20, type = RateLimit.LimitType.USER)
// limit使用注解值，window和message使用配置默认值
public BaseResponse<Void> submit(@RequestBody Data data) {
    // ...
}
```

### 2. 根据用户限流

```java
@PostMapping("/submit")
@RateLimit(limit = 20, window = 60, type = RateLimit.LimitType.USER)
public BaseResponse<Void> submit(@RequestBody Data data) {
    // 每个用户每分钟最多20次请求
}
```

### 3. 根据IP+用户限流

```java
@PostMapping("/vote")
@RateLimit(limit = 1, window = 60, type = RateLimit.LimitType.IP_USER)
public BaseResponse<Void> vote(@RequestBody VoteRequest request) {
    // 每个IP+用户组合每分钟最多1次请求
}
```

### 4. 全局限流

```java
@PostMapping("/send-sms")
@RateLimit(limit = 1000, window = 60, type = RateLimit.LimitType.GLOBAL)
public BaseResponse<Void> sendSms(@RequestBody SmsRequest request) {
    // 全局每分钟最多1000次请求
}
```

### 5. 自定义限流key

```java
@PostMapping("/check")
@RateLimit(key = "check:#{#request.phone}", limit = 5, window = 60)
public BaseResponse<Void> check(@RequestBody CheckRequest request) {
    // 根据手机号限流，每个手机号每分钟最多5次
}
```

## 五、限流响应

当限流触发时，系统会：

1. **记录日志**: 在日志中记录限流触发信息
2. **抛出异常**: 抛出`BusinessException`异常，状态码429
3. **返回错误**: 返回统一的错误响应

**响应示例**:
```json
{
    "code": 429,
    "message": "请求过于频繁，请稍后再试",
    "data": null,
    "timestamp": "2024-01-01T12:00:00"
}
```

## 六、配置说明

### 1. 配置文件位置

限流配置在 `application.yml` 中：

```yaml
# 限流配置（防止DDOS和CC攻击）
rate-limit:
  # 是否启用全局IP限流
  enabled: true
  # 全局IP限流配置
  global-ip:
    # 时间窗口内允许的最大请求数
    limit: 100
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "请求过于频繁，请稍后再试"
  # 登录接口限流配置（更严格）
  login:
    # 时间窗口内允许的最大请求数
    limit: 5
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "登录请求过于频繁，请稍后再试"
    # 登录接口路径（支持多个，用逗号分隔）
    paths: "/admin/auth/login,/api/h5/auth/login,/api/auth/login"
  # 注册接口限流配置
  register:
    # 时间窗口内允许的最大请求数
    limit: 3
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "注册请求过于频繁，请稍后再试"
    # 注册接口路径（支持多个，用逗号分隔）
    paths: "/api/h5/user/register"
```

### 2. 配置说明

**全局IP限流** (`global-ip`):
- `limit`: 每个IP在时间窗口内允许的最大请求数
- `window`: 时间窗口（秒）
- `message`: 限流触发时的提示信息

**登录接口限流** (`login`):
- `limit`: 每个IP在时间窗口内允许的最大登录尝试次数
- `window`: 时间窗口（秒）
- `message`: 限流触发时的提示信息
- `paths`: 登录接口路径列表，用逗号分隔

**注册接口限流** (`register`):
- `limit`: 每个IP在时间窗口内允许的最大注册尝试次数
- `window`: 时间窗口（秒）
- `message`: 限流触发时的提示信息
- `paths`: 注册接口路径列表，用逗号分隔

### 3. 动态调整

修改配置后，重启应用即可生效。建议：
- 开发环境：可以设置较宽松的限流
- 生产环境：根据实际流量调整限流参数
- 高并发场景：可以适当提高限流阈值

### 2. Redis配置

限流功能依赖Redis，确保：
- Redis服务正常运行
- `RedisUtil`已正确配置
- Redis连接池配置合理

### 3. 拦截器顺序

在`ServerWebMvcConfig`中，拦截器执行顺序：
1. **限流拦截器** (order=1) - 最先执行，防止无效请求消耗资源
2. **访问日志拦截器** (order=2)
3. **权限拦截器** (order=3) - 最后执行

## 七、防护效果

### 1. DDOS防护

- ✅ 全局IP限流：防止单个IP发起大量请求
- ✅ 分布式限流：基于Redis，支持多实例部署
- ✅ 自动过期：限流计数自动过期，无需手动清理

### 2. CC防护

- ✅ 接口级限流：针对特定接口设置限流规则
- ✅ 多维度限流：支持IP、用户、IP+用户、全局等多种限流方式
- ✅ 登录保护：登录接口使用更严格的限流规则

### 3. 性能优化

- ✅ 异步处理：限流检查不影响业务逻辑
- ✅ Redis缓存：使用Redis实现高性能限流
- ✅ 异常容错：Redis异常时允许请求通过，不影响业务

## 八、监控建议

### 1. 日志监控

监控限流触发的日志：
```
限流触发: key=rate_limit:..., count=101, limit=100
登录接口限流触发: ip=192.168.1.1, uri=/api/h5/auth/login
```

### 2. Redis监控

监控Redis中的限流key：
- Key格式: `rate_limit:*`
- 过期时间: 根据window参数设置
- 值: 当前请求计数

### 3. 告警设置

建议设置告警规则：
- 某个IP频繁触发限流
- 某个接口限流触发率过高
- Redis限流相关异常

## 九、最佳实践

1. **登录接口**: 使用严格的限流（如每分钟5次）
2. **注册接口**: 使用较严格的限流（如每分钟3次）
3. **查询接口**: 使用适中的限流（如每分钟100次）
4. **写操作接口**: 使用较严格的限流（如每分钟10-20次）
5. **敏感操作**: 使用最严格的限流（如每分钟1-2次）

## 十、注意事项

1. **Redis依赖**: 限流功能依赖Redis，确保Redis可用
2. **时间同步**: 多实例部署时，确保服务器时间同步
3. **限流粒度**: 根据业务需求选择合适的限流粒度
4. **异常处理**: Redis异常时，系统允许请求通过，避免影响正常业务
5. **性能影响**: 限流检查会增加少量性能开销，但可以防止系统过载

## 十一、配置化优势

### 1. 无需修改代码

所有限流参数都可以通过配置文件调整：
- ✅ 修改 `application.yml` 中的 `rate-limit` 配置
- ✅ 重启应用即可生效
- ✅ 无需重新编译代码

### 2. 环境差异化配置

可以为不同环境设置不同的限流参数：

**开发环境** (`application-dev.yml`):
```yaml
rate-limit:
  enabled: true
  global-ip:
    limit: 1000  # 开发环境可以设置较大值
    window: 60
  login:
    limit: 50   # 开发环境可以设置较大值
    window: 60
```

**生产环境** (`application-prod.yml`):
```yaml
rate-limit:
  enabled: true
  global-ip:
    limit: 100   # 生产环境使用较小值
    window: 60
  login:
    limit: 5     # 生产环境使用较小值
    window: 60
```

### 3. 注解与配置的配合

**注解值为0或空时，使用配置默认值**:
```java
@RateLimit(type = RateLimit.LimitType.IP)
// limit=0, window=0, message="" 时，使用配置文件的默认值
```

**注解有值时，优先使用注解值**:
```java
@RateLimit(limit = 10, window = 30, type = RateLimit.LimitType.USER)
// 注解值会覆盖配置文件的默认值
```

**混合使用**:
```java
@RateLimit(limit = 20, type = RateLimit.LimitType.IP)
// limit使用注解值，window和message使用配置默认值
```

### 4. 配置优先级

1. **注解值** > **配置默认值**
2. 如果注解中 `limit=0` 或 `window=0`，则使用配置默认值
3. 如果注解中 `message=""`，则使用配置默认值

### 5. 配置示例

**完全使用配置**:
```java
@RateLimit(type = RateLimit.LimitType.IP)
// 所有参数都从配置读取
```

**部分使用配置**:
```java
@RateLimit(limit = 10, type = RateLimit.LimitType.IP)
// limit使用注解值，window和message使用配置
```

**完全覆盖配置**:
```java
@RateLimit(limit = 20, window = 30, message = "自定义提示", type = RateLimit.LimitType.IP)
// 所有参数都使用注解值
```

## 十二、配置示例

### 1. 基础配置（application.yml）

```yaml
# 限流配置（防止DDOS和CC攻击）
rate-limit:
  # 是否启用全局IP限流
  enabled: true
  # 全局IP限流配置
  global-ip:
    # 时间窗口内允许的最大请求数
    limit: 100
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "请求过于频繁，请稍后再试"
  # 登录接口限流配置（更严格）
  login:
    # 时间窗口内允许的最大请求数
    limit: 5
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "登录请求过于频繁，请稍后再试"
    # 登录接口路径（支持多个，用逗号分隔）
    paths: "/admin/auth/login,/api/h5/auth/login,/api/auth/login"
  # 注册接口限流配置
  register:
    # 时间窗口内允许的最大请求数
    limit: 3
    # 时间窗口（秒）
    window: 60
    # 限流提示信息
    message: "注册请求过于频繁，请稍后再试"
    # 注册接口路径（支持多个，用逗号分隔）
    paths: "/api/h5/user/register"
```

### 2. 开发环境配置（application-dev.yml）

```yaml
rate-limit:
  enabled: true
  global-ip:
    limit: 1000  # 开发环境可以设置较大值，方便测试
    window: 60
    message: "请求过于频繁，请稍后再试"
  login:
    limit: 50    # 开发环境可以设置较大值
    window: 60
    message: "登录请求过于频繁，请稍后再试"
    paths: "/admin/auth/login,/api/h5/auth/login,/api/auth/login"
  register:
    limit: 20    # 开发环境可以设置较大值
    window: 60
    message: "注册请求过于频繁，请稍后再试"
    paths: "/api/h5/user/register"
```

### 3. 生产环境配置（application-prod.yml）

```yaml
rate-limit:
  enabled: true
  global-ip:
    limit: 100   # 生产环境使用较小值
    window: 60
    message: "请求过于频繁，请稍后再试"
  login:
    limit: 5     # 生产环境使用较小值，防止暴力破解
    window: 60
    message: "登录请求过于频繁，请稍后再试"
    paths: "/admin/auth/login,/api/h5/auth/login,/api/auth/login"
  register:
    limit: 3     # 生产环境使用较小值，防止恶意注册
    window: 60
    message: "注册请求过于频繁，请稍后再试"
    paths: "/api/h5/user/register"
```

### 4. 配置调整建议

**根据业务场景调整**:
- 查询类接口: 可以设置较大值（如200/60秒）
- 写操作接口: 通过注解设置较小的限流值（如20/60秒）
- 敏感操作接口: 通过注解设置最严格的限流（如1/300秒）

**根据用户量调整**:
- 小规模应用: limit: 50
- 中规模应用: limit: 100
- 大规模应用: limit: 500

**根据接口特点调整**:
- 登录接口: 严格限流，防止暴力破解（5/60秒）
- 注册接口: 严格限流，防止恶意注册（3/60秒）
- 公开查询接口: 适中限流（100/60秒）

## 十三、扩展建议

1. **白名单机制**: 为特定IP或用户设置白名单，不受限流限制
2. **动态限流**: 根据系统负载动态调整限流阈值（可通过配置中心实现）
3. **限流统计**: 提供限流统计接口，方便监控和分析
4. **配置中心**: 将限流配置放到配置中心（如Nacos、Apollo），支持动态调整无需重启
5. **限流规则管理**: 将限流规则放到数据库，支持通过管理界面动态调整

