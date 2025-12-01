<template>
  <div class="dept-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>部门管理</span>
          <el-button 
            v-permission="'system:dept:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增部门
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="部门名称">
          <el-input v-model="searchForm.deptName" placeholder="请输入部门名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 部门树形表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
      >
        <el-table-column prop="deptName" label="部门名称" min-width="200" />
        <el-table-column prop="deptCode" label="部门编码" width="150" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:dept:add'"
              type="primary" 
              link 
              size="small"
              :icon="Plus"
              @click="handleAddChild(row)"
            >
              新增子部门
            </el-button>
            <el-button 
              v-permission="'system:dept:edit'"
              type="primary" 
              link 
              size="small"
              :icon="Edit"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:dept:delete'"
              type="danger" 
              link 
              size="small"
              :icon="Delete"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 部门表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="deptTreeOptions"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            placeholder="请选择上级部门"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="formData.deptCode" placeholder="请输入部门编码（唯一）" />
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="formData.leader" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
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
          <el-input 
            v-model="formData.remark" 
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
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
import { Plus, Edit, Delete, Search, Refresh } from '@element-plus/icons-vue'
import {
  getDeptTree,
  getAllDepts,
  getDeptById,
  createDept,
  updateDept,
  deleteDept
} from '@/api/dept'

const loading = ref(false)
const tableData = ref([])
const deptTreeOptions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentDeptId = ref(null)
const formRef = ref(null)

const searchForm = reactive({
  deptName: '',
  status: null
})

const formData = reactive({
  parentId: 0,
  deptName: '',
  deptCode: '',
  leader: '',
  phone: '',
  email: '',
  sort: 0,
  status: 1,
  remark: ''
})

const formRules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  deptCode: [{ required: true, message: '请输入部门编码', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑部门' : '新增部门')

// 获取部门树形列表
const fetchDeptTree = async () => {
  loading.value = true
  try {
    const res = await getDeptTree()
    if (res.code === 200) {
      tableData.value = res.data || []
      // 同时获取平铺列表用于树形选择器
      const allRes = await getAllDepts()
      if (allRes.code === 200) {
        deptTreeOptions.value = buildTreeOptions(allRes.data || [])
      }
    }
  } catch (error) {
    ElMessage.error('获取部门列表失败')
  } finally {
    loading.value = false
  }
}

// 构建树形选择器选项
const buildTreeOptions = (depts) => {
  const options = []
  const deptMap = new Map()
  
  // 先创建所有节点的映射
  depts.forEach(dept => {
    deptMap.set(dept.id, { ...dept, children: [] })
  })
  
  // 构建树形结构
  depts.forEach(dept => {
    const node = deptMap.get(dept.id)
    if (dept.parentId === null || dept.parentId === 0) {
      options.push(node)
    } else {
      const parent = deptMap.get(dept.parentId)
      if (parent) {
        parent.children.push(node)
      }
    }
  })
  
  return options
}

// 搜索
const handleSearch = () => {
  fetchDeptTree()
}

// 重置
const handleReset = () => {
  searchForm.deptName = ''
  searchForm.status = null
  fetchDeptTree()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  currentDeptId.value = null
  formData.parentId = 0
  dialogVisible.value = true
  resetForm()
}

// 新增子部门
const handleAddChild = (row) => {
  isEdit.value = false
  currentDeptId.value = null
  formData.parentId = row.id
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  currentDeptId.value = row.id
  try {
    const res = await getDeptById(row.id)
    if (res.code === 200) {
      Object.assign(formData, {
        parentId: res.data.parentId || 0,
        deptName: res.data.deptName,
        deptCode: res.data.deptCode || '',
        leader: res.data.leader || '',
        phone: res.data.phone || '',
        email: res.data.email || '',
        sort: res.data.sort || 0,
        status: res.data.status,
        remark: res.data.remark || ''
      })
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取部门详情失败')
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该部门吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteDept(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchDeptTree()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '删除失败')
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
          const res = await updateDept(currentDeptId.value, formData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchDeptTree()
          } else {
            ElMessage.error(res.message || '更新失败')
          }
        } else {
          const res = await createDept(formData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchDeptTree()
          } else {
            ElMessage.error(res.message || '创建失败')
          }
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || (isEdit.value ? '更新失败' : '创建失败'))
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    parentId: 0,
    deptName: '',
    deptCode: '',
    leader: '',
    phone: '',
    email: '',
    sort: 0,
    status: 1,
    remark: ''
  })
  formRef.value?.resetFields()
}

onMounted(() => {
  fetchDeptTree()
})
</script>

<style scoped>
.dept-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>

