# SpringBoot4 数据库ER图

> **文档版本**：v1.0.0  
> **最后更新**：2024年  
> **数据库**：MySQL 8.0+  
> **字符集**：utf8mb4

## 目录

- [一、核心模块关系图](#一核心模块关系图)
- [二、完整ER图关系](#二完整er图关系)
- [三、核心实体详细说明](#三核心实体详细说明)
- [四、数据流向](#四数据流向)
- [五、外键约束](#五外键约束)
- [六、索引设计](#六索引设计)
- [七、数据完整性约束](#七数据完整性约束)
- [八、ER图可视化](#八er图可视化)
- [九、表统计](#九表统计)
- [十、设计原则](#十设计原则)
- [十一、扩展建议](#十一扩展建议)

## 一、核心模块关系图

### 1. RBAC权限系统

```
sys_user (系统用户)
    │
    ├── sys_user_role (用户角色关联) ──┐
    │                                    │
    └────────────────────────────────────┼──> sys_role (角色)
                                         │
                                         ├── sys_role_permission (角色权限关联) ──┐
                                         │                                        │
                                         └────────────────────────────────────────┼──> sys_permission (权限)
                                                                                  │
                                                                                  └──> (自关联 parent_id)
```

**关系说明：**
- `sys_user` ←→ `sys_role`：多对多关系，通过 `sys_user_role` 关联
- `sys_role` ←→ `sys_permission`：多对多关系，通过 `sys_role_permission` 关联
- `sys_permission`：自关联，通过 `parent_id` 实现树形结构（菜单层级）

### 2. 代理系统

```
sys_user (系统用户)
    │
    └──> agent (代理) ──┐
         │              │
         │              ├──> (自关联 parent_agent_id) 多级代理
         │              │
         │              └──> user_agent (用户代理关系) ──┐
         │                                                │
         └────────────────────────────────────────────────┼──> h5_user (H5用户)
                                                          │
                                                          └──> h5_user_profile (H5用户详情)
                                                               │
                                                               └──> agent (冗余字段)
```

**关系说明：**
- `sys_user` → `agent`：多对一（可选），一个后台用户可以关联一个代理
- `agent` → `agent`：自关联，通过 `parent_agent_id` 实现多级代理
- `agent` ←→ `h5_user`：多对多关系，通过 `user_agent` 关联
- `h5_user` → `h5_user_profile`：一对一关系，通过 `user_id` 关联
- `h5_user_profile` → `agent`：多对一（冗余字段，便于查询）

### 3. H5用户系统

```
h5_user (H5用户主表)
    │
    └──> h5_user_profile (H5用户详情表)
         │
         ├──> agent_id (代理ID，冗余字段)
         │
         └──> inviter_id (邀请人ID，H5用户之间的邀请)
              │
              └──> (自关联，指向 h5_user.id)
```

**关系说明：**
- `h5_user` → `h5_user_profile`：一对一关系，主表存储基础信息，详情表存储扩展信息
- `h5_user_profile` → `h5_user`：自关联，通过 `inviter_id` 实现用户之间的邀请关系

### 4. 字典系统

```
sys_dict (字典类型)
    │
    └──> sys_dict_item (字典项)
         │
         └──> dict_code (关联字典类型的code)
```

**关系说明：**
- `sys_dict` → `sys_dict_item`：一对多关系，一个字典类型可以有多个字典项
- 通过 `dict_code` 字段关联（非外键，使用编码关联）

### 5. 日志系统

```
sys_user (系统用户)
    │
    ├──> sys_operate_log (操作日志)
    ├──> sys_access_log (访问日志)
    └──> sys_error_log (错误日志)
```

**关系说明：**
- `sys_user` → 日志表：一对多关系（可选，未登录时user_id为null）
- 日志表独立存储，通过 `user_id` 关联用户

### 6. 其他系统表

```
sys_config (系统配置表) - 独立表，无关联
sys_slow_sql_log (慢SQL日志表) - 独立表，无关联
sys_translate_message (翻译消息表) - 独立表，无关联
user (基础用户表) - 独立表，历史遗留
```

## 二、完整ER图关系

### 表关系矩阵

| 主表 | 关联表 | 关系类型 | 关联方式 | 说明 |
|------|--------|---------|---------|------|
| sys_user | sys_role | 多对多 | sys_user_role | 用户角色关联 |
| sys_role | sys_permission | 多对多 | sys_role_permission | 角色权限关联 |
| sys_permission | sys_permission | 一对多 | parent_id | 权限树形结构 |
| sys_user | agent | 多对一 | sys_user_id | 后台用户关联代理（可选） |
| agent | agent | 一对多 | parent_agent_id | 多级代理 |
| agent | h5_user | 多对多 | user_agent | 代理与H5用户关联 |
| h5_user | h5_user_profile | 一对一 | user_id | 用户详情 |
| h5_user_profile | h5_user | 多对一 | inviter_id | 用户邀请关系 |
| h5_user_profile | agent | 多对一 | agent_id | 代理信息（冗余） |
| sys_dict | sys_dict_item | 一对多 | dict_code | 字典项 |
| sys_user | sys_operate_log | 一对多 | user_id | 操作日志（可选） |
| sys_user | sys_access_log | 一对多 | user_id | 访问日志（可选） |
| sys_user | sys_error_log | 一对多 | user_id | 错误日志（可选） |

## 三、核心实体详细说明

### 1. 用户体系

#### sys_user (系统用户/后台用户)
- **用途**：后台管理系统用户
- **关键字段**：username, password, status
- **关联关系**：
  - 通过 `sys_user_role` 关联角色
  - 可选关联 `agent`（作为代理）

#### h5_user (H5用户/前端用户)
- **用途**：前端H5用户
- **关键字段**：username, password, email, phone, status
- **关联关系**：
  - 一对一关联 `h5_user_profile`（用户详情）
  - 通过 `user_agent` 关联代理
  - 通过 `inviter_id` 实现用户邀请关系

#### h5_user_profile (H5用户详情)
- **用途**：存储H5用户的扩展信息
- **关键字段**：user_id, agent_id, real_name, address, points, member_level
- **关联关系**：
  - 一对一关联 `h5_user`
  - 冗余存储 `agent_id`, `agent_name`, `agent_code`（便于查询）

### 2. 代理体系

#### agent (代理)
- **用途**：代理信息管理
- **关键字段**：agent_name, agent_code, invite_code, sys_user_id, parent_agent_id
- **关联关系**：
  - 可选关联 `sys_user`（后台用户）
  - 自关联 `parent_agent_id`（多级代理）
  - 通过 `user_agent` 关联H5用户

#### user_agent (用户代理关系)
- **用途**：H5用户与代理的关联关系
- **关键字段**：agent_id, user_id, status, bind_time
- **关联关系**：
  - 多对一关联 `agent`
  - 多对一关联 `h5_user`

### 3. 权限体系

#### sys_role (角色)
- **用途**：角色管理
- **关键字段**：name, code, status
- **关联关系**：
  - 通过 `sys_user_role` 关联用户
  - 通过 `sys_role_permission` 关联权限

#### sys_permission (权限)
- **用途**：权限/菜单管理
- **关键字段**：name, code, type, parent_id, path, component
- **关联关系**：
  - 自关联 `parent_id`（树形结构）
  - 通过 `sys_role_permission` 关联角色

### 4. 字典体系

#### sys_dict (字典类型)
- **用途**：字典类型定义
- **关键字段**：name, code, status
- **关联关系**：
  - 一对多关联 `sys_dict_item`

#### sys_dict_item (字典项)
- **用途**：字典项定义
- **关键字段**：dict_code, label, value, sort
- **关联关系**：
  - 多对一关联 `sys_dict`（通过dict_code）

### 5. 日志体系

#### sys_operate_log (操作日志)
- **用途**：记录用户操作
- **关键字段**：user_id, module, operate_type, url, params, result
- **关联关系**：
  - 可选关联 `sys_user`

#### sys_access_log (访问日志)
- **用途**：记录所有访问请求
- **关键字段**：user_id, method, url, status_code, execution_time
- **关联关系**：
  - 可选关联 `sys_user`

#### sys_error_log (错误日志)
- **用途**：记录系统错误
- **关键字段**：user_id, error_type, error_message, error_stack
- **关联关系**：
  - 可选关联 `sys_user`

## 四、数据流向

### 用户注册流程
```
H5用户注册
    ↓
h5_user (创建基础信息)
    ↓
h5_user_profile (创建详情信息)
    ↓
通过 agentInviteCode 绑定代理
    ↓
user_agent (建立代理关系)
    ↓
更新 h5_user_profile.agent_id
```

### 权限验证流程
```
用户登录
    ↓
sys_user (验证用户)
    ↓
sys_user_role (获取用户角色)
    ↓
sys_role_permission (获取角色权限)
    ↓
sys_permission (获取权限详情)
```

### 代理管理流程
```
创建代理
    ↓
agent (创建代理信息)
    ↓
可选关联 sys_user
    ↓
生成 invite_code
    ↓
H5用户通过 invite_code 绑定
    ↓
user_agent (建立关系)
```

## 五、外键约束

### 已定义的外键

1. **agent → sys_user**
   - `fk_agent_sys_user`: `agent.sys_user_id` → `sys_user.id`
   - 删除策略：`ON DELETE SET NULL`（删除用户时，代理的sys_user_id设为null）

2. **user_agent → agent**
   - `fk_user_agent_agent`: `user_agent.agent_id` → `agent.id`
   - 删除策略：`ON DELETE CASCADE`（删除代理时，级联删除关系）

3. **user_agent → h5_user**
   - `fk_user_agent_user`: `user_agent.user_id` → `h5_user.id`
   - 删除策略：`ON DELETE CASCADE`（删除用户时，级联删除关系）

4. **h5_user_profile → h5_user**
   - `fk_h5_user_profile_user`: `h5_user_profile.user_id` → `h5_user.id`
   - 删除策略：`ON DELETE CASCADE`（删除用户时，级联删除详情）

### 未定义外键的关联

以下关联通过业务逻辑维护，未定义数据库外键：

- `sys_user_role`: `user_id` → `sys_user.id`, `role_id` → `sys_role.id`
- `sys_role_permission`: `role_id` → `sys_role.id`, `permission_id` → `sys_permission.id`
- `sys_dict_item`: `dict_code` → `sys_dict.code`（使用编码关联）
- `h5_user_profile.inviter_id` → `h5_user.id`（用户邀请关系）
- 日志表的 `user_id` → `sys_user.id`（可选关联）

## 六、索引设计

### 主要索引

1. **唯一索引**
   - `sys_user.username`
   - `sys_role.code`
   - `sys_permission.code`
   - `sys_dict.code`
   - `sys_dict_item(dict_code, value)`
   - `sys_config.config_key`
   - `h5_user.username, email, phone`
   - `h5_user_profile.user_id, id_card, my_invite_code`
   - `agent.agent_code, invite_code, sys_user_id`
   - `user_agent(user_id, status)`

2. **普通索引**
   - 所有表的 `status` 字段（用于状态筛选）
   - 所有表的 `create_time` 字段（用于时间排序）
   - 所有表的 `tenant_id` 字段（用于多租户）
   - 关联字段：`parent_id`, `parent_agent_id`, `agent_id`, `user_id`, `role_id`, `permission_id`

## 七、数据完整性约束

### 业务约束

1. **用户唯一性**
   - `sys_user.username` 唯一
   - `h5_user.username, email, phone` 唯一（可为空）

2. **代理唯一性**
   - `agent.agent_code` 唯一
   - `agent.invite_code` 唯一
   - `agent.sys_user_id` 唯一（一个后台用户只能关联一个代理）

3. **用户代理关系**
   - `user_agent(user_id, status)` 唯一（一个用户只能有一个有效的代理关系）

4. **用户详情**
   - `h5_user_profile.user_id` 唯一（一个用户只能有一个详情记录）

5. **字典项**
   - `sys_dict_item(dict_code, value)` 唯一（同一字典类型下值唯一）

## 八、ER图可视化

### 简化版ER图（文本格式）

```
┌─────────────┐
│  sys_user   │
│  (后台用户)  │
└──────┬──────┘
       │
       ├─────────────────┐
       │                 │
       ▼                 ▼
┌─────────────┐   ┌─────────────┐
│ sys_user_   │   │    agent    │
│   role      │   │   (代理)    │
└──────┬──────┘   └──────┬──────┘
       │                 │
       ▼                 │
┌─────────────┐          │
│  sys_role   │          │
│   (角色)    │          │
└──────┬──────┘          │
       │                 │
       ▼                 │
┌─────────────┐          │
│ sys_role_   │          │
│ permission  │          │
└──────┬──────┘          │
       │                 │
       ▼                 │
┌─────────────┐          │
│sys_permission│          │
│   (权限)    │          │
└─────────────┘          │
                         │
                         ▼
                  ┌─────────────┐
                  │ user_agent  │
                  │(用户代理关系)│
                  └──────┬──────┘
                         │
                         ▼
                  ┌─────────────┐
                  │   h5_user   │
                  │  (H5用户)   │
                  └──────┬──────┘
                         │
                         ▼
                  ┌─────────────┐
                  │h5_user_     │
                  │profile      │
                  │(用户详情)   │
                  └─────────────┘
```

### 完整版ER图（建议使用专业工具绘制）

推荐使用以下工具绘制可视化ER图：

1. **MySQL Workbench**
   - 导入数据库后自动生成ER图
   - 支持反向工程生成ER图
   - 支持导出为PNG/PDF

2. **Navicat**
   - 数据库设计工具
   - 可视化ER图设计
   - 支持数据库同步

3. **dbdiagram.io**
   - 在线ER图工具
   - 支持DBML语法
   - 可导出为PNG/PDF

4. **Draw.io / diagrams.net**
   - 通用绘图工具
   - 支持多种格式导出
   - 可手动绘制ER图

### DBML格式（用于dbdiagram.io）

```dbml
// RBAC权限系统
Table sys_user {
  id bigint [pk]
  username varchar(50) [unique]
  password varchar(255)
  status tinyint
}

Table sys_role {
  id bigint [pk]
  name varchar(50)
  code varchar(50) [unique]
  status tinyint
}

Table sys_permission {
  id bigint [pk]
  parent_id bigint
  name varchar(50)
  code varchar(100) [unique]
  type tinyint
  path varchar(200)
}

Table sys_user_role {
  id bigint [pk]
  user_id bigint
  role_id bigint
}

Table sys_role_permission {
  id bigint [pk]
  role_id bigint
  permission_id bigint
}

// 代理系统
Table agent {
  id bigint [pk]
  agent_name varchar(100)
  agent_code varchar(50) [unique]
  sys_user_id bigint
  invite_code varchar(50) [unique]
  parent_agent_id bigint
  agent_level int
}

Table user_agent {
  id bigint [pk]
  agent_id bigint
  user_id bigint
  status tinyint
}

// H5用户系统
Table h5_user {
  id bigint [pk]
  username varchar(50) [unique]
  password varchar(255)
  email varchar(100) [unique]
  phone varchar(20) [unique]
  status tinyint
}

Table h5_user_profile {
  id bigint [pk]
  user_id bigint [unique]
  agent_id bigint
  inviter_id bigint
  real_name varchar(50)
  points bigint
}

// 字典系统
Table sys_dict {
  id bigint [pk]
  name varchar(50)
  code varchar(50) [unique]
  status tinyint
}

Table sys_dict_item {
  id bigint [pk]
  dict_id bigint
  dict_code varchar(50)
  label varchar(100)
  value varchar(100)
}

// 关系定义
Ref: sys_user_role.user_id > sys_user.id
Ref: sys_user_role.role_id > sys_role.id
Ref: sys_role_permission.role_id > sys_role.id
Ref: sys_role_permission.permission_id > sys_permission.id
Ref: sys_permission.parent_id > sys_permission.id
Ref: agent.sys_user_id > sys_user.id
Ref: agent.parent_agent_id > agent.id
Ref: user_agent.agent_id > agent.id
Ref: user_agent.user_id > h5_user.id
Ref: h5_user_profile.user_id > h5_user.id
Ref: h5_user_profile.agent_id > agent.id
Ref: h5_user_profile.inviter_id > h5_user.id
Ref: sys_dict_item.dict_id > sys_dict.id
```

## 九、表统计

### 表分类统计

| 分类 | 表数量 | 表名 |
|------|--------|------|
| 用户系统 | 3 | sys_user, h5_user, h5_user_profile |
| 代理系统 | 2 | agent, user_agent |
| 权限系统 | 5 | sys_role, sys_permission, sys_user_role, sys_role_permission |
| 字典系统 | 2 | sys_dict, sys_dict_item |
| 配置系统 | 1 | sys_config |
| 日志系统 | 3 | sys_operate_log, sys_access_log, sys_error_log |
| 其他 | 3 | user, sys_slow_sql_log, sys_translate_message |
| **总计** | **19** | |

## 十、设计原则

1. **主表+详情表分离**：`h5_user` 和 `h5_user_profile` 分离，提高查询性能
2. **冗余字段优化**：在关系表中冗余存储常用字段（如agent_name），减少关联查询
3. **软删除**：所有表使用 `deleted` 字段实现逻辑删除
4. **多租户支持**：所有表包含 `tenant_id` 字段
5. **乐观锁**：所有表包含 `version` 字段
6. **审计字段**：所有表包含 `create_time` 和 `update_time`
7. **外键约束**：关键关系使用外键约束，保证数据完整性
8. **索引优化**：为常用查询字段建立索引

## 十一、扩展建议

1. **分表策略**：日志表可按时间分表
2. **读写分离**：日志表可考虑只写不读
3. **缓存策略**：字典、配置等可缓存到Redis
4. **归档策略**：历史日志可定期归档
5. **分区策略**：大表可按时间或租户分区

