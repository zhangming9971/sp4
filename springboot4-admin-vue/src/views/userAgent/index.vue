<template>
  <div class="user-agent-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户代理关系管理</span>
          <el-button 
            v-permission="'user-agent:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            建立关系
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="代理名称">
          <el-input v-model="searchForm.agentName" placeholder="请输入代理名称" clearable />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="已解除" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 关系表格 -->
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
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="agentLevel" label="代理层级" width="100" />
        <el-table-column prop="inviteCode" label="邀请码" width="150" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '已解除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bindTime" label="绑定时间" width="180" />
        <el-table-column prop="unbindTime" label="解除时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'user-agent:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'user-agent:delete'"
              v-if="row.status === 1"
              type="danger" 
              link 
              :icon="Delete" 
              @click="handleUnbind(row)"
            >
              解除关系
            </el-button>
            <el-button 
              v-permission="'user-agent:delete'"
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

    <!-- 建立关系对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="建立用户代理关系"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="代理ID" prop="agentId">
          <el-input-number v-model="formData.agentId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="formData.userId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="邀请码" prop="inviteCode">
          <el-input v-model="formData.inviteCode" placeholder="请输入邀请码（可选）" />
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
      title="关系详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="relationDetail">
        <el-descriptions-item label="代理名称">{{ relationDetail.agentName }}</el-descriptions-item>
        <el-descriptions-item label="代理编码">{{ relationDetail.agentCode }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ relationDetail.username }}</el-descriptions-item>
        <el-descriptions-item label="代理层级">{{ relationDetail.agentLevel }}</el-descriptions-item>
        <el-descriptions-item label="邀请码">{{ relationDetail.inviteCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="relationDetail.status === 1 ? 'success' : 'danger'">
            {{ relationDetail.status === 1 ? '正常' : '已解除' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="绑定时间">{{ relationDetail.bindTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="解除时间">{{ relationDetail.unbindTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ relationDetail.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ relationDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import { 
  getUserAgentList, 
  getUserAgentById, 
  bindAgent, 
  unbindAgent, 
  deleteUserAgent, 
  batchDeleteUserAgents
} from '@/api/userAgent'

const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const formRef = ref(null)
const currentRelationId = ref(null)
const relationDetail = ref(null)

const searchForm = reactive({
  agentName: '',
  username: '',
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const formData = reactive({
  agentId: null,
  userId: null,
  inviteCode: ''
})

const formRules = {
  agentId: [
    { required: true, message: '请输入代理ID', trigger: 'blur' }
  ],
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ]
}

// 获取关系列表
const fetchRelationList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getUserAgentList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取关系列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchRelationList()
}

// 重置
const handleReset = () => {
  searchForm.agentName = ''
  searchForm.username = ''
  searchForm.status = null
  handleSearch()
}

// 新增
const handleAdd = () => {
  dialogVisible.value = true
  resetForm()
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getUserAgentById(row.id)
    if (res.code === 200) {
      relationDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取关系详情失败')
  }
}

// 解除关系
const handleUnbind = (row) => {
  ElMessageBox.confirm('确定要解除该用户代理关系吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await unbindAgent(row.userId)
      if (res.code === 200) {
        ElMessage.success('解除关系成功')
        fetchRelationList()
      }
    } catch (error) {
      ElMessage.error('解除关系失败')
    }
  })
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该关系记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteUserAgent(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchRelationList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的关系')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个关系吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchDeleteUserAgents(ids)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedRows.value = []
        fetchRelationList()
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
        const data = {
          agentId: formData.agentId,
          userId: formData.userId,
          inviteCode: formData.inviteCode || null
        }
        const res = await bindAgent(data)
        if (res.code === 200) {
          ElMessage.success('建立关系成功')
          dialogVisible.value = false
          fetchRelationList()
        }
      } catch (error) {
        ElMessage.error('建立关系失败')
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    agentId: null,
    userId: null,
    inviteCode: ''
  })
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
  currentRelationId.value = null
}

// 表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 分页
const handleSizeChange = () => {
  fetchRelationList()
}

const handlePageChange = () => {
  fetchRelationList()
}

onMounted(() => {
  fetchRelationList()
})
</script>

<style lang="scss" scoped>
.user-agent-management {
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

