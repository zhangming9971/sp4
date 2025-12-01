<template>
  <div class="login-log-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>登录日志管理</span>
          <div>
            <el-button 
              v-permission="'system:login-log:delete'"
              type="danger" 
              :icon="Delete" 
              @click="handleBatchDelete"
              :disabled="selectedRows.length === 0"
            >
              批量删除
            </el-button>
            <el-button 
              v-permission="'system:login-log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(7)"
            >
              清理7天前
            </el-button>
            <el-button 
              v-permission="'system:login-log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(30)"
            >
              清理30天前
            </el-button>
            <el-button 
              v-permission="'system:login-log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(90)"
            >
              清理90天前
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input v-model="searchForm.account" placeholder="请输入登录账号" clearable />
        </el-form-item>
        <el-form-item label="登录IP">
          <el-input v-model="searchForm.loginIp" placeholder="请输入登录IP" clearable />
        </el-form-item>
        <el-form-item label="登录状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="searchForm.riskLevel" placeholder="请选择" clearable>
            <el-option label="正常" :value="0" />
            <el-option label="低风险" :value="1" />
            <el-option label="中风险" :value="2" />
            <el-option label="高风险" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 日志表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="account" label="登录账号" width="120" />
        <el-table-column prop="loginIp" label="登录IP" width="140" />
        <el-table-column prop="loginLocation" label="登录地点" width="180" show-overflow-tooltip />
        <el-table-column prop="deviceType" label="设备类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.deviceType === 'pc' ? 'success' : row.deviceType === 'mobile' ? 'warning' : 'info'">
              {{ row.deviceType || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="browser" label="浏览器" width="150" show-overflow-tooltip />
        <el-table-column prop="os" label="操作系统" width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="登录状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="row.riskLevel === 0 ? 'success' : row.riskLevel === 1 ? 'info' : row.riskLevel === 2 ? 'warning' : 'danger'"
            >
              {{ getRiskLevelText(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="failureReason" label="失败原因" width="150" show-overflow-tooltip />
        <el-table-column prop="riskReason" label="风险原因" width="200" show-overflow-tooltip />
        <el-table-column prop="loginTime" label="登录时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:login-log:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'system:login-log:delete'"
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

    <!-- 详情查看对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="登录日志详情"
      width="900px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ viewData.username || '无' }}</el-descriptions-item>
        <el-descriptions-item label="登录账号">{{ viewData.account }}</el-descriptions-item>
        <el-descriptions-item label="登录IP">{{ viewData.loginIp }}</el-descriptions-item>
        <el-descriptions-item label="登录地点">{{ viewData.loginLocation || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="设备类型">{{ viewData.deviceType || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ viewData.browser || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ viewData.os || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="用户代理">
          <pre style="max-height: 100px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ viewData.userAgent || '无' }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="登录状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="失败原因">{{ viewData.failureReason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag 
            :type="viewData.riskLevel === 0 ? 'success' : viewData.riskLevel === 1 ? 'info' : viewData.riskLevel === 2 ? 'warning' : 'danger'"
          >
            {{ getRiskLevelText(viewData.riskLevel) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="风险原因">{{ viewData.riskReason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="登录时间">{{ viewData.loginTime || '无' }}</el-descriptions-item>
        <el-descriptions-item label="登出时间">{{ viewData.logoutTime || '无' }}</el-descriptions-item>
        <el-descriptions-item label="会话时长">
          {{ viewData.sessionDuration ? formatDuration(viewData.sessionDuration) : '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ viewData.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete } from '@element-plus/icons-vue'
import {
  getLoginLogList,
  deleteLoginLog,
  batchDeleteLoginLogs,
  cleanLoginLogs
} from '@/api/sysUserLoginLog'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const viewDialogVisible = ref(false)
const viewData = ref({})

// 搜索表单
const searchForm = reactive({
  username: '',
  account: '',
  loginIp: '',
  status: null,
  riskLevel: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 20,
  total: 0
})

// 获取风险等级文本
const getRiskLevelText = (level) => {
  const map = {
    0: '正常',
    1: '低风险',
    2: '中风险',
    3: '高风险'
  }
  return map[level] || '未知'
}

// 格式化时长
const formatDuration = (seconds) => {
  if (!seconds) return '0秒'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  const parts = []
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分钟`)
  if (secs > 0) parts.push(`${secs}秒`)
  return parts.join('') || '0秒'
}

// 获取日志列表
const fetchLogList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await getLoginLogList(params)
    if (response.code === 200) {
      tableData.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取日志列表失败')
    }
  } catch (error) {
    console.error('获取日志列表失败:', error)
    ElMessage.error('获取日志列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchLogList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    account: '',
    loginIp: '',
    status: null,
    riskLevel: null
  })
  handleSearch()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 查看详情
const handleView = (row) => {
  viewData.value = { ...row }
  viewDialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条日志吗？', '提示', {
      type: 'warning'
    })
    await deleteLoginLog(row.id)
    ElMessage.success('删除成功')
    fetchLogList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条日志吗？`, '提示', {
      type: 'warning'
    })
    const ids = selectedRows.value.map(row => row.id)
    await batchDeleteLoginLogs(ids)
    ElMessage.success('批量删除成功')
    selectedRows.value = []
    fetchLogList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 快速清理
const handleQuickClean = async (days) => {
  try {
    await ElMessageBox.confirm(`确定要清理 ${days} 天前的日志吗？`, '提示', {
      type: 'warning'
    })
    await cleanLoginLogs(days)
    ElMessage.success('清理成功')
    fetchLogList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清理失败:', error)
      ElMessage.error('清理失败')
    }
  }
}

// 分页变化
const handleSizeChange = () => {
  pagination.pageNo = 1
  fetchLogList()
}

const handlePageChange = () => {
  fetchLogList()
}

// 初始化
onMounted(() => {
  fetchLogList()
})
</script>

<style scoped>
.login-log-management {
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

