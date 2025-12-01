<template>
  <div class="permission-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <el-button 
            v-permission="'system:permission:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增权限
          </el-button>
        </div>
      </template>

      <!-- 权限树表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        :tree-props="{ children: 'children' }"
        border
        style="width: 100%"
      >
        <el-table-column prop="name" label="权限名称" width="200" />
        <el-table-column prop="code" label="权限编码" width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'primary' : 'success'">
              {{ row.type === 1 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="200" />
        <el-table-column prop="component" label="组件路径" width="200" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:permission:add'"
              type="primary" 
              link 
              :icon="Plus" 
              @click="handleAddChild(row)"
            >
              添加子项
            </el-button>
            <el-button 
              v-permission="'system:permission:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:permission:delete'"
              type="danger" 
              link 
              :icon="Delete" 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 权限表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="父级权限">
          <el-select
            v-model="formData.parentId"
            placeholder="请选择父级权限"
            clearable
          >
            <el-option label="顶级权限" :value="0" />
            <el-option
              v-for="item in flatPermissionList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限名称" prop="name">
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="权限编码" prop="code">
          <el-input v-model="formData.code" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="formData.type">
            <el-radio :label="1">菜单</el-radio>
            <el-radio :label="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="formData.type === 1" label="路由路径" prop="path">
          <el-input v-model="formData.path" />
        </el-form-item>
        <el-form-item v-if="formData.type === 1" label="组件路径" prop="component">
          <el-input v-model="formData.component" />
        </el-form-item>
        <el-form-item v-if="formData.type === 1" label="图标" prop="icon">
          <el-input v-model="formData.icon" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getPermissionList, createPermission, updatePermission, deletePermission } from '@/api/permission'

const loading = ref(false)
const tableData = ref([])
const permissionTree = ref([])
const flatPermissionList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentPermissionId = ref(null)

const formData = reactive({
  parentId: 0,
  name: '',
  code: '',
  type: 1,
  path: '',
  component: '',
  icon: '',
  sort: 0,
  status: 1,
  remark: ''
})

const formRules = {
  name: [
    { required: true, message: '请输入权限名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入权限编码', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑权限' : '新增权限')

// 获取权限列表
const fetchPermissionList = async () => {
  loading.value = true
  try {
    const res = await getPermissionList()
    if (res.code === 200) {
      tableData.value = res.data || []
      // 构建树形结构用于树选择器
      permissionTree.value = buildTree(res.data || [])
      // 扁平化列表用于下拉选择
      flatPermissionList.value = flattenPermissions(permissionTree.value)
    }
  } catch (error) {
    ElMessage.error('获取权限列表失败')
  } finally {
    loading.value = false
  }
}

// 构建树形结构
const buildTree = (data, parentId = 0) => {
  const result = []
  for (const item of data) {
    if (item.parentId === parentId) {
      const children = buildTree(data, item.id)
      if (children.length > 0) {
        item.children = children
      }
      result.push(item)
    }
  }
  return result
}

// 扁平化权限列表（用于下拉选择）
const flattenPermissions = (data) => {
  const result = []
  for (const item of data) {
    result.push(item)
    if (item.children && item.children.length > 0) {
      result.push(...flattenPermissions(item.children))
    }
  }
  return result
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 添加子项
const handleAddChild = (row) => {
  isEdit.value = false
  formData.parentId = row.id
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  currentPermissionId.value = row.id
  Object.assign(formData, {
    parentId: row.parentId || 0,
    name: row.name,
    code: row.code,
    type: row.type,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sort: row.sort || 0,
    status: row.status,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该权限吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deletePermission(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchPermissionList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          const res = await updatePermission(currentPermissionId.value, formData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchPermissionList()
          }
        } else {
          const res = await createPermission(formData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchPermissionList()
          }
        }
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    parentId: formData.parentId || 0,
    name: '',
    code: '',
    type: 1,
    path: '',
    component: '',
    icon: '',
    sort: 0,
    status: 1,
    remark: ''
  })
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
  currentPermissionId.value = null
  formData.parentId = 0
}

onMounted(() => {
  fetchPermissionList()
})
</script>

<style lang="scss" scoped>
.permission-management {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>

