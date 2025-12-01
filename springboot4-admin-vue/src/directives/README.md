# Directives 目录

存放 Vue 自定义指令。

## 指令列表

### v-permission

权限指令，根据用户权限控制元素显示/隐藏。

**使用示例**：
```vue
<!-- 需要单个权限 -->
<el-button v-permission="'system:user:add'">新增</el-button>

<!-- 需要多个权限（OR 逻辑，只要有一个即可） -->
<el-button v-permission="['system:user:add', 'system:user:edit']">新增/编辑</el-button>
```

**注意**：如果用户没有权限，元素会被从 DOM 中移除。

### v-role

角色指令，根据用户角色控制元素显示/隐藏。

**使用示例**：
```vue
<!-- 需要单个角色 -->
<el-button v-role="'admin'">管理员操作</el-button>

<!-- 需要多个角色（OR 逻辑，只要有一个即可） -->
<el-button v-role="['admin', 'manager']">管理员/经理操作</el-button>
```

**注意**：如果用户没有角色，元素会被从 DOM 中移除。


