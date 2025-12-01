<template>
  <div class="agent-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>代理管理</span>
          <el-button 
            v-permission="'agent:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增代理
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="代理名称">
          <el-input v-model="searchForm.agentName" placeholder="请输入代理名称" clearable />
        </el-form-item>
        <el-form-item label="代理编码">
          <el-input v-model="searchForm.agentCode" placeholder="请输入代理编码" clearable />
        </el-form-item>
        <el-form-item label="代理类型">
          <el-select v-model="searchForm.agentType" placeholder="请选择类型" clearable>
            <el-option label="个人代理" :value="1" />
            <el-option label="企业代理" :value="2" />
          </el-select>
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

      <!-- 代理表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="agentName" label="代理名称" width="150" />
        <el-table-column prop="agentCode" label="代理编码" width="120" />
        <el-table-column prop="inviteCode" label="邀请码" width="150" />
        <el-table-column prop="sysUsername" label="关联后台用户" width="120" />
        <el-table-column prop="agentType" label="代理类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.agentType === 1 ? 'primary' : 'success'">
              {{ row.agentType === 1 ? '个人代理' : '企业代理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="agentLevel" label="代理等级" width="100" />
        <el-table-column prop="region" label="代理区域" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'agent:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'agent:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'agent:edit'"
              type="primary" 
              link 
              :icon="Refresh" 
              @click="handleRegenerateInviteCode(row)"
            >
              重新生成邀请码
            </el-button>
            <el-button 
              v-permission="'agent:edit'"
              type="warning" 
              link 
              :icon="row.status === 1 ? 'CircleClose' : 'CircleCheck'"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button 
              v-permission="'agent:delete'"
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

      <!-- 批量操作 -->
      <div v-if="selectedRows.length > 0" class="batch-actions">
        <el-button type="danger" :icon="Delete" @click="handleBatchDelete">批量删除</el-button>
      </div>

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

    <!-- 代理表单对话框 -->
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
        label-width="120px"
      >
        <el-form-item label="代理名称" prop="agentName">
          <el-input v-model="formData.agentName" />
        </el-form-item>
        <el-form-item label="关联后台用户" prop="sysUserId">
          <el-input v-model="formData.sysUserId" placeholder="请输入后台用户ID（可选）" />
        </el-form-item>
        <el-form-item label="代理类型" prop="agentType">
          <el-radio-group v-model="formData.agentType">
            <el-radio :label="1">个人代理</el-radio>
            <el-radio :label="2">企业代理</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="企业名称" prop="companyName" v-if="formData.agentType === 2">
          <el-input v-model="formData.companyName" />
        </el-form-item>
        <el-form-item label="统一社会信用代码" prop="creditCode" v-if="formData.agentType === 2">
          <el-input v-model="formData.creditCode" />
        </el-form-item>
        <el-form-item label="联系人姓名" prop="contactName">
          <el-input v-model="formData.contactName" />
        </el-form-item>
        <el-form-item label="联系人电话" prop="contactPhone">
          <el-input v-model="formData.contactPhone" />
        </el-form-item>
        <el-form-item label="联系人邮箱" prop="contactEmail">
          <el-input v-model="formData.contactEmail" />
        </el-form-item>
        <el-form-item label="代理区域" prop="region">
          <el-input v-model="formData.region" />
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

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="代理详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="agentDetail">
        <el-descriptions-item label="代理名称">{{ agentDetail.agentName }}</el-descriptions-item>
        <el-descriptions-item label="代理编码">{{ agentDetail.agentCode }}</el-descriptions-item>
        <el-descriptions-item label="邀请码">{{ agentDetail.inviteCode }}</el-descriptions-item>
        <el-descriptions-item label="关联后台用户">{{ agentDetail.sysUsername || '-' }}</el-descriptions-item>
        <el-descriptions-item label="代理类型">
          <el-tag :type="agentDetail.agentType === 1 ? 'primary' : 'success'">
            {{ agentDetail.agentType === 1 ? '个人代理' : '企业代理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="代理等级">{{ agentDetail.agentLevel }}</el-descriptions-item>
        <el-descriptions-item label="联系人姓名">{{ agentDetail.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人电话">{{ agentDetail.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人邮箱">{{ agentDetail.contactEmail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="代理区域">{{ agentDetail.region || '-' }}</el-descriptions-item>
        <el-descriptions-item label="企业名称" v-if="agentDetail.agentType === 2">{{ agentDetail.companyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="统一社会信用代码" v-if="agentDetail.agentType === 2">{{ agentDetail.creditCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="agentDetail.status === 1 ? 'success' : 'danger'">
            {{ agentDetail.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ agentDetail.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ agentDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import { 
  getAgentList, 
  getAgentById, 
  createAgent, 
  updateAgent, 
  deleteAgent, 
  batchDeleteAgents,
  updateAgentStatus,
  regenerateInviteCode
} from '@/api/agent'

const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentAgentId = ref(null)
const agentDetail = ref(null)

const searchForm = reactive({
  agentName: '',
  agentCode: '',
  agentType: null,
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const formData = reactive({
  agentName: '',
  sysUserId: null,
  agentType: 1,
  companyName: '',
  creditCode: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  region: '',
  status: 1,
  remark: ''
})

const formRules = {
  agentName: [
    { required: true, message: '请输入代理名称', trigger: 'blur' }
  ],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  contactEmail: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑代理' : '新增代理')

// 获取代理列表
const fetchAgentList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getAgentList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取代理列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchAgentList()
}

// 重置
const handleReset = () => {
  searchForm.agentName = ''
  searchForm.agentCode = ''
  searchForm.agentType = null
  searchForm.status = null
  handleSearch()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  currentAgentId.value = row.id
  Object.assign(formData, {
    agentName: row.agentName || '',
    sysUserId: row.sysUserId || null,
    agentType: row.agentType || 1,
    companyName: row.companyName || '',
    creditCode: row.creditCode || '',
    contactName: row.contactName || '',
    contactPhone: row.contactPhone || '',
    contactEmail: row.contactEmail || '',
    region: row.region || '',
    status: row.status,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getAgentById(row.id)
    if (res.code === 200) {
      agentDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取代理详情失败')
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该代理吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteAgent(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchAgentList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的代理')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个代理吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchDeleteAgents(ids)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedRows.value = []
        fetchAgentList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 切换状态
const handleToggleStatus = (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const statusText = newStatus === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要${statusText}该代理吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await updateAgentStatus(row.id, newStatus)
      if (res.code === 200) {
        ElMessage.success(`${statusText}成功`)
        fetchAgentList()
      }
    } catch (error) {
      ElMessage.error(`${statusText}失败`)
    }
  })
}

// 重新生成邀请码
const handleRegenerateInviteCode = (row) => {
  ElMessageBox.confirm('确定要重新生成邀请码吗？原邀请码将失效。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await regenerateInviteCode(row.id)
      if (res.code === 200) {
        ElMessage.success('重新生成邀请码成功')
        fetchAgentList()
      }
    } catch (error) {
      ElMessage.error('重新生成邀请码失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = { ...formData }
        if (data.sysUserId === '') {
          data.sysUserId = null
        }
        
        if (isEdit.value) {
          const res = await updateAgent(currentAgentId.value, data)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchAgentList()
          }
        } else {
          const res = await createAgent(data)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchAgentList()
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
    agentName: '',
    sysUserId: null,
    agentType: 1,
    companyName: '',
    creditCode: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    region: '',
    status: 1,
    remark: ''
  })
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
  currentAgentId.value = null
}

// 表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 分页
const handleSizeChange = () => {
  fetchAgentList()
}

const handlePageChange = () => {
  fetchAgentList()
}

onMounted(() => {
  fetchAgentList()
})
</script>

<style lang="scss" scoped>
.agent-management {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .batch-actions {
    margin-top: 20px;
    margin-bottom: 10px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

