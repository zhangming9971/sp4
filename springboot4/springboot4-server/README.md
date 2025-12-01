# SpringBoot4 Server 模块

Server 模块用于统一启动 Admin 和 API 功能，适用于单机部署场景。

## 功能特性

- ✅ 同时启动 Admin 和 API 功能
- ✅ 统一端口（8080）
- ✅ 统一配置管理
- ✅ 统一拦截器配置
- ✅ 减少资源占用
- ✅ 简化部署流程

## 启动方式

### Maven 启动

```bash
mvn spring-boot:run -pl springboot4-server
```

### IDE 启动

直接运行 `org.co.server.ServerApplication` 类的 `main` 方法。

## 接口路径

启动后，可以通过以下路径访问：

- **Admin 接口**: `http://localhost:8080/admin/**`
  - 登录: `POST http://localhost:8080/admin/auth/login`
  - 用户管理: `GET http://localhost:8080/admin/system/users`
  - 角色管理: `GET http://localhost:8080/admin/system/roles`
  - 权限管理: `GET http://localhost:8080/admin/system/permissions`

- **API 接口**: `http://localhost:8080/api/**`
  - H5用户登录: `POST http://localhost:8080/api/h5/user/login`
  - H5用户注册: `POST http://localhost:8080/api/h5/user/register`
  - API认证: `POST http://localhost:8080/api/auth/login`

## 配置说明

### 端口配置

默认端口为 8080，可以在 `application.yml` 中修改：

```yaml
server:
  port: 8080
```

### Context Path

不设置 context-path，通过路径前缀区分：
- Admin: `/admin/**`
- API: `/api/**`

### 拦截器配置

统一在 `ServerWebMvcConfig` 中配置拦截器，执行顺序（按order值）：
1. **限流拦截器** (order=1) - 全局IP限流、登录/注册接口特殊限流，防止DDOS和CC攻击
2. **访问日志拦截器** (order=2) - 记录所有API访问日志
3. **权限拦截器** (order=3) - JWT Token验证、用户权限检查、租户ID设置

## 模块说明

**springboot4-server** 是项目的**唯一启动入口**，统一启动所有功能模块：

- **启动类**: `org.co.server.ServerApplication`
- **端口**: 8080
- **Context Path**: `/`（通过路径前缀区分功能）
- **功能**: 同时启动 Admin、API、H5 API 所有功能
- **优势**: 
  - 只需启动一个应用
  - 统一管理配置和拦截器
  - 减少资源占用
  - 简化部署流程

**注意**: 项目现在只有一个启动入口，不再使用其他模块的独立启动方式。

## 启动流程

### Spring Boot 启动流程

```
1. 加载 application.yml 基础配置文件
   ↓
2. 通过 spring.config.import 导入 application-shared.yml 共享配置
   ↓
3. 根据 spring.profiles.active 加载 application-{profile}.yml 环境配置（dev/prod）
   ↓
4. 扫描并注册 @Component、@Service、@Configuration 等Bean
   - 配置类：MyBatisPlusConfig、RedisConfig、RedissonConfig、I18nConfig等
   - 拦截器：RateLimitInterceptor、AccessLogInterceptor、PermissionInterceptor
   - 处理器：MyTenantLineHandler、MyDynamicTableNameHandler
   - 服务类：各种Service实现
   ↓
5. 执行 @PostConstruct 方法
   - MyBatisPlusConfig.addSlowSqlInterceptor() - 注册慢SQL拦截器
   ↓
6. 注册拦截器（WebMvcConfigurer.addInterceptors）
   - ServerWebMvcConfig（统一注册所有拦截器）
   ↓
7. 执行 CommandLineRunner（InitDataRunner）
   - 初始化默认管理员用户（如果不存在）
   ↓
8. 启动完成，监听端口（默认8080）
```

### 拦截器执行顺序

拦截器执行顺序（按order值排序）：

1. **限流拦截器**（order=1）
   - 类：`RateLimitInterceptor`
   - 功能：全局IP限流、登录/注册接口特殊限流
   - 排除路径：`/error`, `/favicon.ico`, `/swagger-ui/**`, `/v3/api-docs/**`, `/actuator/**`, 静态资源
   - **优先级最高**：防止无效请求消耗资源

2. **访问日志拦截器**（order=2）
   - 类：`AccessLogInterceptor`
   - 功能：记录所有API访问日志
   - 排除路径：`/error`, `/favicon.ico`, `/swagger-ui/**`, `/v3/api-docs/**`, `/actuator/**`

3. **权限拦截器**（order=3）
   - 类：`PermissionInterceptor`
   - 功能：JWT Token验证、用户权限检查、租户ID设置（设置到UserContext和TenantContext）
   - 排除路径：公开接口（登录、注册、公开API等）

### 配置文件结构

**所有配置文件统一放在 `springboot4-server` 模块下**：

```
springboot4-server/
  └── src/main/resources/
      ├── application.yml              # 基础配置（端口、应用名、profile、导入shared配置）
      ├── application-shared.yml       # 共享配置（数据库、Redis、MyBatis、JWT、限流等）
      ├── application-dev.yml          # 开发环境配置（MyBatis日志、日志级别、限流阈值）
      └── application-prod.yml         # 生产环境配置（MyBatis日志、日志级别、限流阈值）
```

**配置加载顺序**（从高到低）：
1. `application-{profile}.yml`（环境特定配置，如 application-dev.yml）
2. `application-shared.yml`（共享配置，包含数据库、Redis、MyBatis等通用配置）
3. `application.yml`（基础配置）

### 初始化流程

**InitDataRunner（初始化默认数据）**

执行时机：应用启动完成后（CommandLineRunner）

功能：
1. 检查是否存在`admin`用户
2. 如果不存在，创建默认管理员用户：
   - 用户名：`admin`
   - 密码：`admin123`（会自动加密）
   - 昵称：系统管理员
3. 为`admin`用户分配`admin`角色（如果角色存在）

## 启动检查清单

### 启动前检查

- [ ] MySQL服务已启动
- [ ] Redis服务已启动
- [ ] 数据库已创建（springboot4）
- [ ] 数据库表已创建（执行schema.sql）
- [ ] 配置文件中的数据库连接信息正确
- [ ] 配置文件中的Redis连接信息正确
- [ ] JWT密钥已修改（生产环境）

### 启动后验证

- [ ] 应用成功启动，无错误日志
- [ ] 端口8080已监听
- [ ] 默认管理员用户已创建（首次启动）
- [ ] 可以访问健康检查接口（如果有）
- [ ] 可以访问登录接口：`POST /admin/auth/login`
- [ ] 可以访问公开接口：`GET /api/public/**`

## 使用场景

**推荐使用 Server 模块的场景：**
- 单机部署
- 开发环境
- 小型项目
- 需要统一管理配置

**使用独立模块的场景：**
- 需要分别部署 Admin 和 API
- 需要不同的端口和配置
- 大型分布式系统

