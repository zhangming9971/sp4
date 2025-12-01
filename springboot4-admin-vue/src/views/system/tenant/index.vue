<template>
  <div class="tenant-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>租户管理</span>
          <el-button 
            v-permission="'system:tenant:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增租户
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="租户名称">
          <el-input v-model="searchForm.tenantName" placeholder="请输入租户名称" clearable />
        </el-form-item>
        <el-form-item label="租户编码">
          <el-input v-model="searchForm.tenantCode" placeholder="请输入租户编码" clearable />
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

      <!-- 租户表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="tenantName" label="租户名称" width="150" />
        <el-table-column prop="tenantCode" label="租户编码" width="150" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="150" />
        <el-table-column prop="contactEmail" label="联系邮箱" width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="到期时间" width="180">
          <template #default="{ row }">
            {{ row.expireTime || '永久有效' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:tenant:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:tenant:delete'"
              type="danger" 
              link 
              :icon="Delete"
              :disabled="row.tenantCode === 'system'"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNo"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 租户表单对话框 -->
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
        <el-form-item label="租户名称" prop="tenantName">
          <el-input v-model="formData.tenantName" placeholder="请输入租户名称" />
        </el-form-item>
        <el-form-item label="租户编码" prop="tenantCode">
          <el-input 
            v-model="formData.tenantCode" 
            placeholder="请输入租户编码（唯一）"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="联系人姓名" prop="contactName">
          <el-input v-model="formData.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="formData.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="到期时间" prop="expireTime">
          <el-date-picker
            v-model="formData.expireTime"
            type="datetime"
            placeholder="选择到期时间（留空表示永久有效）"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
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
  getTenantList,
  getTenantById,
  createTenant,
  updateTenant,
  deleteTenant
} from '@/api/tenant'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentTenantId = ref(null)
const formRef = ref(null)

const searchForm = reactive({
  tenantName: '',
  tenantCode: '',
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const formData = reactive({
  tenantName: '',
  tenantCode: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  status: 1,
  expireTime: null,
  remark: ''
})

const formRules = {
  tenantName: [{ required: true, message: '请输入租户名称', trigger: 'blur' }],
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑租户' : '新增租户')

// 获取租户列表
const fetchTenantList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getTenantList(params)
    if (res.code === 200) {
      if (Array.isArray(res.data)) {
        tableData.value = res.data
        pagination.total = res.data.length
      } else if (res.data?.list) {
        tableData.value = res.data.list
        pagination.total = res.data.total || 0
      } else if (res.data?.records) {
        tableData.value = res.data.records
        pagination.total = res.data.total || 0
      } else {
        tableData.value = []
        pagination.total = 0
      }
    }
  } catch (error) {
    ElMessage.error('获取租户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchTenantList()
}

// 重置
const handleReset = () => {
  searchForm.tenantName = ''
  searchForm.tenantCode = ''
  searchForm.status = null
  handleSearch()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  currentTenantId.value = null
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  currentTenantId.value = row.id
  try {
    const res = await getTenantById(row.id)
    if (res.code === 200) {
      Object.assign(formData, {
        tenantName: res.data.tenantName,
        tenantCode: res.data.tenantCode,
        contactName: res.data.contactName || '',
        contactPhone: res.data.contactPhone || '',
        contactEmail: res.data.contactEmail || '',
        status: res.data.status,
        expireTime: res.data.expireTime || null,
        remark: res.data.remark || ''
      })
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取租户详情失败')
  }
}

// 删除
const handleDelete = (row) => {
  if (row.tenantCode === 'system') {
    ElMessage.warning('系统租户不可删除')
    return
  }
  ElMessageBox.confirm('确定要删除该租户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteTenant(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchTenantList()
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
          const res = await updateTenant(currentTenantId.value, formData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchTenantList()
          } else {
            ElMessage.error(res.message || '更新失败')
          }
        } else {
          const res = await createTenant(formData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchTenantList()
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
    tenantName: '',
    tenantCode: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    status: 1,
    expireTime: null,
    remark: ''
  })
  formRef.value?.resetFields()
}

// 分页
const handleSizeChange = () => {
  fetchTenantList()
}

const handlePageChange = () => {
  fetchTenantList()
}

onMounted(() => {
  fetchTenantList()
})
</script>

<style scoped>
.tenant-management {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

