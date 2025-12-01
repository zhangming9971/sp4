# Components 目录

存放公共组件，可在多个页面中复用。

## 组件列表

### PageHeader

页面头部组件，用于显示页面标题、描述和额外操作。

**使用示例**：
```vue
<PageHeader title="用户管理" description="管理系统用户信息">
  <template #extra>
    <el-button type="primary">新增用户</el-button>
  </template>
</PageHeader>
```

### TablePage

表格页面组件，集成了搜索表单、工具栏、表格和分页。

**使用示例**：
```vue
<TablePage
  title="用户列表"
  :loading="loading"
  :table-data="tableData"
  :search-form="searchForm"
  @search="handleSearch"
  @reset="handleReset"
>
  <template #search-form>
    <el-form-item label="用户名">
      <el-input v-model="searchForm.username" />
    </el-form-item>
  </template>
  
  <template #toolbar>
    <el-button type="primary">导出</el-button>
  </template>
  
  <el-table-column prop="username" label="用户名" />
</TablePage>
```

### Permission

权限控制组件，根据用户权限或角色控制内容显示。

**使用示例**：
```vue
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

<!-- 需要角色 -->
<Permission role="admin">
  <el-button type="danger">删除</el-button>
</Permission>
```
