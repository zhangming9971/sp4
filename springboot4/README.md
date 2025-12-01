# Spring Boot 4 多模块项目

这是一个基于 Spring Boot 4 的多模块 Maven 项目脚手架，采用分层架构设计，便于大型项目的开发和管理。

## 项目结构

```
springboot4/
├── pom.xml                              # 父 POM（聚合器）
├── springboot4-dependencies/           # 版本定义模块
│   └── pom.xml                         # 统一管理所有依赖版本
├── springboot4-common/                  # 公共模块
│   ├── pom.xml
│   └── src/main/java/org/co/common/
│       ├── Constants.java              # 公共常量类
│       └── entity/
│           ├── BaseEntity.java          # 基础实体类
│           └── User.java                # 用户实体类示例
├── springboot4-api/                     # API 接口模块
│   ├── pom.xml
│   └── src/main/java/org/co/api/
│       └── dto/
│           └── BaseResponse.java        # 基础响应类
├── springboot4-service/                 # 服务层模块
│   ├── pom.xml
│   └── src/main/java/org/co/service/
│       ├── HelloService.java           # 业务服务类
│       ├── UserService.java            # 用户服务接口
│       ├── impl/
│       │   └── UserServiceImpl.java    # 用户服务实现
│       └── mapper/
│           └── UserMapper.java          # 用户 Mapper 接口
└── springboot4-web/                     # Web 层模块
    ├── pom.xml
    └── src/main/
        ├── java/org/co/
        │   ├── SpringBoot4Application.java  # 启动类
        │   ├── config/
        │   │   └── MyBatisPlusConfig.java   # MyBatis-Plus 配置
        │   └── controller/
        │       ├── HelloController.java     # Hello 控制器
        │       └── UserController.java     # 用户控制器
        └── resources/
            ├── application.yml              # 主配置文件
            ├── application-dev.yml          # 开发环境配置
            ├── application-prod.yml         # 生产环境配置
            └── db/
                └── schema.sql              # 数据库初始化脚本
```

## 模块说明

### 1. springboot4-dependencies（版本定义模块）
- **职责**: 统一管理所有依赖的版本号
- **特点**: 
  - 只包含 `pom.xml`，没有源代码
  - 使用 `<properties>` 定义所有版本号
  - 使用 `<dependencyManagement>` 管理依赖版本
  - 被父 POM 引用，所有子模块通过继承获得版本管理
- **优势**: 
  - 版本集中管理，便于维护
  - 避免版本冲突
  - 升级依赖时只需修改一处

### 2. springboot4-common（公共模块）
- **职责**: 存放公共类、工具类、常量、枚举、实体类等
- **依赖**: 仅依赖 Spring Boot Validation（用于数据验证）
- **示例**: 
  - `Constants.java` - 公共常量定义
  - `BaseEntity.java` - 基础实体类
  - `User.java` - 用户实体类示例
  - `RedisUtil.java` - Redis 工具类
  - `RedissonUtil.java` - Redisson 工具类

### 3. springboot4-api（API 接口模块）
- **职责**: 存放 DTO（数据传输对象）、请求响应类、API 接口定义等
- **依赖**: 
  - `springboot4-common` - 公共模块
  - Spring Boot Validation
- **示例**: `BaseResponse.java` - 统一响应格式

### 4. springboot4-service（服务层模块）
- **职责**: 存放业务逻辑处理、服务接口和实现、数据访问层（Mapper）
- **依赖**:
  - `springboot4-common` - 公共模块
  - `springboot4-api` - API 模块
  - Spring Boot Starter
  - MyBatis-Plus Spring Boot 4 Starter (mybatis-plus-spring-boot4-starter)
  - MySQL Connector
  - Spring Boot Data Redis
  - Redisson Spring Boot Starter
- **示例**: 
  - `HelloService.java` - 业务服务实现
  - `UserService.java` - 用户服务接口
  - `UserServiceImpl.java` - 用户服务实现
  - `UserMapper.java` - 用户数据访问接口
  - `RedisService.java` - Redis 服务示例
  - `RedissonService.java` - Redisson 服务示例

### 5. springboot4-web（Web 层模块）
- **职责**: 存放控制器、启动类、配置文件、MyBatis 配置等
- **依赖**:
  - `springboot4-common` - 公共模块
  - `springboot4-api` - API 模块
  - `springboot4-service` - 服务层模块
  - Spring Boot Starter Web
  - Spring Boot DevTools
  - Spring Boot Properties Migrator
- **示例**: 
  - `HelloController.java` - REST 控制器
  - `UserController.java` - 用户控制器
  - `MyBatisPlusConfig.java` - MyBatis-Plus 配置类
  - `RedisConfig.java` - Redis 配置类（RedisTemplate 序列化配置）
  - `RedissonConfig.java` - Redisson 配置类（自定义连接池参数，可选）
  - `SpringBoot4Application.java` - 启动类（包含 @MapperScan）

## 技术栈

- **Spring Boot**: 4.0.0-RC2
- **Java**: 25
- **Maven**: 构建工具
- **Jakarta EE**: 11
- **Lombok**: 简化代码（可选）
- **MySQL**: 8.0.33
- **MyBatis**: 3.5.16
- **MyBatis-Plus**: 3.5.14 (Spring Boot 4 专用版本)
- **Redis**: Spring Data Redis
- **Redisson**: 3.25.2

## 模块依赖关系

### 业务模块依赖关系
```
springboot4-web
    ├── springboot4-service
    │   ├── springboot4-api
    │   │   └── springboot4-common
    │   └── springboot4-common
    ├── springboot4-api
    │   └── springboot4-common
    └── springboot4-common
```

### 版本管理关系
```
springboot4 (父 POM)
    └── springboot4-dependencies (版本定义)
        └── 所有子模块通过继承获得版本管理
```

## 快速开始

### 1. 编译整个项目

```bash
mvn clean compile
```

### 2. 运行项目

```bash
cd springboot4-web
mvn spring-boot:run
```

或者从根目录运行：

```bash
mvn spring-boot:run -pl springboot4-web
```

### 3. 初始化数据库

1. 确保 MySQL 服务已启动
2. 执行 `springboot4-web/src/main/resources/db/schema.sql` 脚本创建数据库和表
3. 修改 `application.yml` 中的数据库连接配置（默认：root/root）

### 4. 访问应用

启动后，访问以下地址：

- Hello API: http://localhost:8080/api/hello
- 用户列表: http://localhost:8080/api/users
- 获取用户: http://localhost:8080/api/users/{id}

### 4. 构建可执行 JAR

```bash
mvn clean package
```

构建完成后，在 `springboot4-web/target` 目录下会生成可执行的 JAR 文件。

## 开发指南

### 添加新功能

1. **实体类/工具类**: 放在 `springboot4-common` 模块
2. **DTO/请求响应类**: 放在 `springboot4-api` 模块
3. **业务逻辑**: 放在 `springboot4-service` 模块
4. **控制器**: 放在 `springboot4-web` 模块

### 模块间依赖规则

- **版本管理**: 所有依赖版本由 `springboot4-dependencies` 模块统一管理
- **业务模块依赖**: 只能从上层模块依赖下层模块，不能反向依赖
  - `springboot4-common` 不依赖任何其他业务模块
  - `springboot4-api` 只能依赖 `springboot4-common`
  - `springboot4-service` 可以依赖 `springboot4-api` 和 `springboot4-common`
  - `springboot4-web` 可以依赖所有其他模块
- **版本引用**: 子模块引用其他模块时不需要指定版本号，由 `dependencyManagement` 统一管理

### 配置管理

- 配置文件统一放在 `springboot4-web/src/main/resources/` 目录
- 使用 YAML 格式 (`application.yml`)
- 使用 `spring-boot-properties-migrator` 自动检测过时的配置属性

### 数据库配置

在 `application.yml` 中配置数据库连接：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/springboot4?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root
```

### Redis 和 Redisson 配置

Redis 和 Redisson 共用一套配置，Redisson Spring Boot Starter 会自动使用 Spring Data Redis 的配置：

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: # Redis 密码，如果没有密码则留空
      database: 0
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms
```

**配置说明**: 
- **统一配置**: Redis 和 Redisson 共用 `spring.data.redis` 配置
- **自动集成**: Redisson Spring Boot Starter 会自动从 `spring.data.redis` 读取连接信息（host、port、password、database）
- **自定义参数**: 如果需要自定义 Redisson 的连接池等参数，可以在 `RedissonConfig` 配置类中设置
- **无需重复**: 不需要单独配置 Redisson 的连接信息，避免配置重复和不一致

### MyBatis Plus 配置

在 `application.yml` 中配置 MyBatis Plus：

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.slf4j.Slf4jImpl
  global-config:
    db-config:
      id-type: auto
      table-underline: true
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: org.co.common.entity
```

### MyBatis-Plus 集成说明

本项目使用 **MyBatis-Plus 3.5.14** 的 Spring Boot 4 专用版本 (`mybatis-plus-spring-boot4-starter`)，完全兼容 Spring Boot 4 和 Jakarta EE 11。

#### 关键配置点

1. **@MapperScan 注解**: 在启动类上配置，自动扫描并注册 Mapper 接口
   ```java
   @SpringBootApplication
   @MapperScan("org.co.service.mapper")
   public class SpringBoot4Application { ... }
   ```

2. **自动配置**: 使用 `mybatis-plus-spring-boot4-starter` 时，MyBatis-Plus 会自动配置 `SqlSessionFactory`，无需手动配置

3. **插件集成**: 已集成以下 MyBatis-Plus 插件：
   - ✅ 自动分页插件 (PaginationInnerInterceptor)
   - ✅ 多租户插件 (TenantLineInnerInterceptor)
   - ✅ 动态表名插件 (DynamicTableNameInnerInterceptor)
   - ✅ 乐观锁插件 (OptimisticLockerInnerInterceptor)
   - ✅ SQL 性能规范插件 (IllegalSQLInnerInterceptor)
   - ✅ 防止全表更新与删除插件 (BlockAttackInnerInterceptor)
   
   详细配置说明见下方"MyBatis-Plus 插件配置"章节

4. **环境配置**: 
   - 开发环境 (`application-dev.yml`): 使用 `stdout` 输出 SQL 日志
   - 生产环境 (`application-prod.yml`): 使用 `slf4j` 输出 SQL 日志

更多配置选项请参考 [MyBatis-Plus 官方配置文档](https://baomidou.com/getting-started/config/)

### MyBatis-Plus 使用

#### 1. 实体类
继承 `BaseEntity`，使用 `@TableName` 指定表名：
```java
@Data
@TableName("user")
public class User extends BaseEntity {
    private String username;
    private String password;
}
```

#### 2. Mapper 接口
继承 `BaseMapper<T>`，无需编写基础 CRUD 方法：
```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 可添加自定义查询方法
}
```

#### 3. Service 层
- **Service 接口**: 继承 `IService<T>`
- **Service 实现**: 继承 `ServiceImpl<M, T>` 并实现 Service 接口

#### 4. 常用操作示例

```java
// 分页查询（自动分页插件）
Page<User> page = new Page<>(1, 10);
Page<User> result = userService.page(page);

// 条件查询（自动添加租户ID条件）
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getUsername, "admin");
List<User> users = userService.list(wrapper);

// 根据 ID 查询
User user = userService.getById(1L);

// 保存（自动填充租户ID、创建时间等）
User newUser = new User();
newUser.setUsername("test");
userService.save(newUser);

// 更新（自动处理乐观锁版本号）
user.setEmail("test@example.com");
userService.updateById(user);

// 删除（逻辑删除，自动更新 deleted 字段）
userService.removeById(1L);

// 动态表名（分表场景）
MyDynamicTableNameHandler.setTableName("user", "user_2024");
List<User> users = userService.list();
MyDynamicTableNameHandler.clearTableName();
```

#### 5. 环境切换

通过 `spring.profiles.active` 指定环境：
```bash
# 开发环境
java -jar app.jar --spring.profiles.active=dev

# 生产环境
java -jar app.jar --spring.profiles.active=prod
```

### Redis 和 Redisson 使用

#### 1. Redis 工具类 (RedisUtil)

提供基础的 Redis 操作：

```java
@Autowired
private RedisUtil redisUtil;

// 设置缓存
redisUtil.set("key", "value");

// 设置缓存，带过期时间（秒）
redisUtil.set("key", "value", 60, TimeUnit.SECONDS);

// 获取缓存
Object value = redisUtil.get("key");

// 删除缓存
redisUtil.delete("key");

// 判断键是否存在
Boolean exists = redisUtil.hasKey("key");
```

#### 2. Redisson 工具类 (RedissonUtil)

提供分布式锁、分布式集合等高级功能：

```java
@Autowired
private RedissonUtil redissonUtil;

// 使用分布式锁
redissonUtil.executeWithLock("lock:key", () -> {
    // 执行业务逻辑
    return result;
});

// 使用分布式锁，带超时时间
redissonUtil.executeWithLock("lock:key", 10, TimeUnit.SECONDS, () -> {
    // 执行业务逻辑
    return result;
});

// 获取分布式锁
RLock lock = redissonUtil.getLock("lock:key");
try {
    lock.lock();
    // 执行业务逻辑
} finally {
    if (lock.isHeldByCurrentThread()) {
        lock.unlock();
    }
}

// 获取分布式 Map
RMap<String, Object> map = redissonUtil.getMap("myMap");
map.put("key", "value");

// 获取分布式 Set
RSet<String> set = redissonUtil.getSet("mySet");
set.add("value");

// 获取分布式队列
RQueue<String> queue = redissonUtil.getQueue("myQueue");
queue.offer("value");
```

#### 3. Redis 服务示例

```java
@Autowired
private RedisService redisService;

// 设置缓存
redisService.setCache("user:1", user);

// 设置缓存，带过期时间
redisService.setCache("user:1", user, 3600);

// 获取缓存
User user = (User) redisService.getCache("user:1");
```

#### 4. Redisson 服务示例

```java
@Autowired
private RedissonService redissonService;

// 使用分布式锁执行任务
redissonService.executeWithLock("task:lock", () -> {
    // 执行需要加锁的任务
});

// 使用分布式锁，带超时时间
redissonService.executeWithLock("task:lock", 10, TimeUnit.SECONDS, () -> {
    // 执行需要加锁的任务
});
```

## Maven 命令

### 编译所有模块
```bash
mvn clean compile
```

### 打包所有模块
```bash
mvn clean package
```

### 安装到本地仓库
```bash
mvn clean install
```

### 只编译/打包指定模块
```bash
mvn clean compile -pl springboot4-common
mvn clean package -pl springboot4-web
```

### 跳过测试
```bash
mvn clean install -DskipTests
```

## 注意事项

- **Java 版本要求**: JDK 21 或更高版本（当前使用 JDK 25）
- **Spring Boot 4 特性**:
  - 全面支持 Jakarta EE 11
  - 要求 Java 21+（已满足）
  - 增强的原生镜像支持
  - 简化的 Web 控制器
- 如果使用 Lombok，需要在 IDE 中安装 Lombok 插件
- Spring Boot DevTools 仅在开发环境生效
- `spring-boot-properties-migrator` 会在运行时检测过时的配置属性并提供迁移建议

## Spring Boot 4 升级说明

本项目已升级到 Spring Boot 4.0.0-RC2，主要变化包括：

1. **Jakarta EE 11**: 全面迁移到 Jakarta EE 11，不再使用 `javax.*` 包
2. **Java 版本**: 最低要求 Java 21（当前使用 Java 25）
3. **模块化 Starter**: Spring Boot 4 引入了新的模块化 starter 架构
4. **配置迁移**: 使用 `spring-boot-properties-migrator` 自动检测和迁移过时的配置属性

### 迁移检查

运行应用时，`spring-boot-properties-migrator` 会自动检查配置文件中是否有过时的属性，并在控制台输出迁移建议。

## MyBatis-Plus 详细配置

### Spring Boot 4 集成要点

#### 1. 依赖配置

使用 Spring Boot 4 专用 starter：
```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot4-starter</artifactId>
    <version>3.5.14</version>
</dependency>
```

**注意**: `mybatis-plus-spring-boot4-starter` 从 MyBatis-Plus 3.5.13 版本开始提供，专门用于 Spring Boot 4 集成。

#### 2. @MapperScan 配置

在启动类上添加 `@MapperScan` 注解，指定 Mapper 接口所在的包路径：

```java
@SpringBootApplication
@MapperScan("org.co.service.mapper")
public class SpringBoot4Application {
    public static void main(String[] args) {
        SpringApplication.run(SpringBoot4Application.class, args);
    }
}
```

#### 3. 自动配置

使用 `mybatis-plus-spring-boot4-starter` 时，MyBatis-Plus 会自动配置：
- `SqlSessionFactory` - 无需手动配置
- `SqlSessionTemplate` - 自动配置
- Mapper 接口扫描和注册

#### 4. 配置文件说明

主要配置项：

```properties
# MyBatis Plus 配置
mybatis-plus.configuration.map-underscore-to-camel-case=true
mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.slf4j.Slf4jImpl
mybatis-plus.global-config.db-config.id-type=auto
mybatis-plus.global-config.db-config.table-underline=true
mybatis-plus.global-config.db-config.logic-delete-field=deleted
mybatis-plus.global-config.db-config.logic-delete-value=1
mybatis-plus.global-config.db-config.logic-not-delete-value=0
mybatis-plus.mapper-locations=classpath*:/mapper/**/*.xml
mybatis-plus.type-aliases-package=org.co.common.entity

# 多租户配置
mybatis-plus.tenant.tenant-id-column=tenant_id
mybatis-plus.tenant.ignore-tables=sys_config,sys_dict,sys_log
```

#### 5. 环境配置

- **开发环境** (`application-dev.properties`): 使用 `stdout` 输出 SQL 日志，方便调试
- **生产环境** (`application-prod.properties`): 使用 `slf4j` 输出 SQL 日志

### MyBatis-Plus 插件配置

本项目集成了 MyBatis-Plus 的以下插件，所有插件已配置在 `MyBatisPlusConfig` 中。

#### 1. 自动分页插件 (PaginationInnerInterceptor)

**功能**: 自动处理分页查询，支持多种数据库

**配置**:
```java
PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
paginationInterceptor.setMaxLimit(1000L);  // 单页最大条数限制
paginationInterceptor.setOverflow(false);  // 溢出总页数后不处理
```

**使用示例**:
```java
// 分页查询
Page<User> page = new Page<>(1, 10);
Page<User> result = userService.page(page);
```

**参考文档**: [分页插件](https://baomidou.com/pages/97710a/)

#### 2. 多租户插件 (TenantLineInnerInterceptor)

**功能**: 自动在 SQL 中添加租户ID条件，实现多租户数据隔离

**配置**:
- 处理器: `MyTenantLineHandler`
- 配置类: `TenantProperties`
- 租户字段: 通过 `mybatis-plus.tenant.tenant-id-column` 配置（默认: `tenant_id`）
- 忽略表: 通过 `mybatis-plus.tenant.ignore-tables` 配置（默认: `sys_config`, `sys_dict`, `sys_log`）

**配置文件示例**:
```yaml
mybatis-plus:
  tenant:
    tenant-id-column: tenant_id
    ignore-tables:
      - sys_config
      - sys_dict
      - sys_log
```

**使用说明**:
1. 实体类需要包含 `tenantId` 字段
2. 在 `MyTenantLineHandler.getCurrentTenantId()` 中实现获取租户ID的逻辑
3. 可通过 ThreadLocal、Request Header、JWT Token 等方式获取租户ID

**使用示例**:
```java
// 查询时自动添加 tenant_id = ? 条件
List<User> users = userService.list();  // 自动过滤当前租户数据
```

**参考文档**: [多租户插件](https://baomidou.com/pages/aef2f2/)

#### 3. 动态表名插件 (DynamicTableNameInnerInterceptor)

**功能**: 根据业务规则动态修改表名，支持分表、分库等场景

**配置**:
- 处理器: `MyDynamicTableNameHandler`

**使用说明**:
1. 在业务代码中调用 `MyDynamicTableNameHandler.setTableName()` 设置动态表名
2. 请求结束后调用 `MyDynamicTableNameHandler.clearTableName()` 清除映射

**使用示例**:
```java
// 设置动态表名（如按年份分表）
MyDynamicTableNameHandler.setTableName("user", "user_2024");
List<User> users = userService.list();  // 查询 user_2024 表

// 清除动态表名映射
MyDynamicTableNameHandler.clearTableName();
```

**参考文档**: [动态表名插件](https://baomidou.com/pages/2a45ff/)

#### 4. 乐观锁插件 (OptimisticLockerInnerInterceptor)

**功能**: 自动处理乐观锁，防止并发更新冲突

**配置**:
- 实体类字段: `version` (使用 `@Version` 注解)
- 更新时自动递增版本号

**使用说明**:
1. 实体类需要包含 `version` 字段，并添加 `@Version` 注解
2. 更新时如果版本号不匹配，会抛出 `OptimisticLockException`

**使用示例**:
```java
// 更新时自动检查版本号
User user = userService.getById(1L);
user.setUsername("newName");
userService.updateById(user);  // 自动递增 version 字段
```

**参考文档**: [乐观锁插件](https://baomidou.com/pages/0d93c0/)

#### 5. SQL 性能规范插件 (IllegalSQLInnerInterceptor)

**功能**: 拦截并禁止执行不规范的 SQL，防止性能问题

**拦截的 SQL 类型**:
- 全表更新: `UPDATE table SET ...` (无 WHERE 条件)
- 全表删除: `DELETE FROM table` (无 WHERE 条件)
- 无索引查询: 检测慢查询

**使用说明**:
- 插件自动拦截，无需额外配置
- 执行不规范 SQL 时会抛出异常

**参考文档**: [非法SQL拦截插件](https://baomidou.com/pages/1c0b88/)

#### 6. 防止全表更新与删除插件 (BlockAttackInnerInterceptor)

**功能**: 防止误操作导致的全表更新或删除

**拦截的 SQL**:
- 全表更新: `UPDATE table SET ...` (无 WHERE 条件)
- 全表删除: `DELETE FROM table` (无 WHERE 条件)

**使用说明**:
- 插件自动拦截，无需额外配置
- 执行全表更新/删除时会抛出 `BlockAttackException`

**参考文档**: [防全表更新与删除插件](https://baomidou.com/pages/f9a237/)

#### 插件执行顺序

插件按照以下顺序执行（从外到内）：

1. **多租户插件** - 添加租户ID条件
2. **动态表名插件** - 修改表名
3. **分页插件** - 添加分页条件
4. **乐观锁插件** - 处理版本号
5. **SQL 性能规范插件** - 检测不规范 SQL
6. **防止全表更新与删除插件** - 防止误操作

#### 数据库字段要求

使用所有插件时，实体类需要包含以下字段：

```sql
`id` BIGINT - 主键ID
`version` INT - 乐观锁版本号
`tenant_id` BIGINT - 租户ID
`deleted` TINYINT - 逻辑删除标识（0-未删除，1-已删除）
`create_time` DATETIME - 创建时间
`update_time` DATETIME - 更新时间
```

这些字段已在 `BaseEntity` 中定义，所有实体类继承 `BaseEntity` 即可。

### MyBatis-Plus 常见问题

#### Q: 为什么使用 mybatis-plus-spring-boot4-starter？

A: Spring Boot 4 使用 Jakarta EE 11，不再使用 `javax.*` 包。`mybatis-plus-spring-boot4-starter` 是专门为 Spring Boot 4 和 Jakarta EE 11 设计的版本，确保完全兼容。

#### Q: 需要手动配置 SqlSessionFactory 吗？

A: 不需要。使用 `mybatis-plus-spring-boot4-starter` 时，MyBatis-Plus 会自动配置 `SqlSessionFactory`。

#### Q: 如何切换日志实现？

A: 通过 `mybatis-plus.configuration.log-impl` 配置：
- 开发环境 (`application-dev.yml`): `org.apache.ibatis.logging.stdout.StdOutImpl`
- 生产环境 (`application-prod.yml`): `org.apache.ibatis.logging.slf4j.Slf4jImpl`

### 数据库初始化说明

#### 使用说明

1. 确保 MySQL 服务已启动
2. 执行 `springboot4-web/src/main/resources/db/schema.sql` 脚本创建数据库和表结构
3. 修改 `application.yml` 中的数据库连接配置

#### 数据库配置

默认配置：
- 数据库名：springboot4
- 用户名：root
- 密码：root
- 端口：3306

请根据实际情况修改配置文件中的数据库连接信息。

#### 表结构说明

**user 表**:
- `id`: 主键，自增
- `version`: 乐观锁版本号
- `tenant_id`: 租户ID
- `deleted`: 逻辑删除标识（0-未删除，1-已删除）
- `username`: 用户名，唯一
- `password`: 密码
- `email`: 邮箱
- `phone`: 手机号
- `create_time`: 创建时间
- `update_time`: 更新时间

## 项目优势

1. **模块化设计**: 清晰的模块划分，便于团队协作
2. **版本集中管理**: 通过 `springboot4-dependencies` 模块统一管理所有依赖版本
3. **依赖管理**: 统一的依赖版本管理，避免版本冲突
4. **代码复用**: 公共代码统一管理，减少重复
5. **易于扩展**: 新增功能时只需在对应模块添加代码
6. **便于测试**: 各模块可独立测试
7. **版本升级便捷**: 升级依赖时只需在版本定义模块修改一处即可

## 版本管理说明

### 如何添加新依赖版本

1. 在 `springboot4-dependencies/pom.xml` 的 `<properties>` 中添加版本号：
```xml
<properties>
    <your-dependency.version>1.0.0</your-dependency.version>
</properties>
```

2. 在 `<dependencyManagement>` 中定义依赖：
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>your-dependency</artifactId>
    <version>${your-dependency.version}</version>
</dependency>
```

3. 在需要使用该依赖的模块中直接引用（无需指定版本）：
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>your-dependency</artifactId>
</dependency>
```

## 文档索引

### 核心文档

- [README.md](./README.md) - 项目主文档（本文档）
- [springboot4-server/README.md](./springboot4-server/README.md) - Server模块文档（启动说明、配置说明）
- [DDOS和CC攻击防护说明.md](./DDOS和CC攻击防护说明.md) - 限流和防护功能说明
- [ER图.md](./ER图.md) - 数据库ER图设计文档

### H5前端文档

- [springboot4-h5-vue/README.md](./springboot4-h5-vue/README.md) - H5前端项目主文档
- [springboot4-h5-vue/docs/API.md](./springboot4-h5-vue/docs/API.md) - H5前端API接口文档
- [springboot4-h5-vue/docs/COMPONENTS.md](./springboot4-h5-vue/docs/COMPONENTS.md) - H5前端组件使用文档
- [springboot4-h5-vue/docs/ENV_CONFIG.md](./springboot4-h5-vue/docs/ENV_CONFIG.md) - H5前端环境变量配置文档
- [springboot4-h5-vue/docs/OPTIMIZATION.md](./springboot4-h5-vue/docs/OPTIMIZATION.md) - H5前端优化文档

### 数据库文档

- [springboot4-server/src/main/resources/db/README_H5_CONFIG.md](./springboot4-server/src/main/resources/db/README_H5_CONFIG.md) - H5配置初始化说明

## 参考文档

- [MyBatis-Plus 官方配置文档](https://baomidou.com/getting-started/config/)
- [MyBatis-Plus 安装文档](https://baomidou.com/getting-started/install/)
- [MyBatis-Plus 使用配置文档](https://baomidou.com/pages/56bac0/)
