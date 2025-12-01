<template>
  <div class="h5-login-log-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>H5用户登录日志</span>
          <div>
            <el-button 
              v-permission="'h5:user:login-log:delete'"
              type="danger" 
              :icon="Delete" 
              @click="handleBatchDelete"
              :disabled="selectedRows.length === 0"
            >
              批量删除
            </el-button>
            <el-button 
              v-permission="'h5:user:login-log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(7)"
            >
              清理7天前
            </el-button>
            <el-button 
              v-permission="'h5:user:login-log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(30)"
            >
              清理30天前
            </el-button>
            <el-button 
              v-permission="'h5:user:login-log:delete'"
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
        <el-form-item label="用户ID">
          <el-input-number v-model="searchForm.userId" :min="0" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input v-model="searchForm.account" placeholder="请输入登录账号" clearable />
        </el-form-item>
        <el-form-item label="登录方式">
          <el-select v-model="searchForm.loginType" placeholder="请选择登录方式" clearable>
            <el-option label="用户名" value="username" />
            <el-option label="邮箱" value="email" />
            <el-option label="手机号" value="phone" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录时间">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateRangeChange"
          />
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
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="account" label="登录账号" width="150" />
        <el-table-column prop="loginType" label="登录方式" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.loginType === 'username'" type="info">用户名</el-tag>
            <el-tag v-else-if="row.loginType === 'email'" type="success">邮箱</el-tag>
            <el-tag v-else-if="row.loginType === 'phone'" type="warning">手机号</el-tag>
            <span v-else>{{ row.loginType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="loginIp" label="登录IP" width="140" />
        <el-table-column prop="loginLocation" label="登录地点" width="150" show-overflow-tooltip />
        <el-table-column prop="deviceType" label="设备类型" width="100" />
        <el-table-column prop="browser" label="浏览器" width="120" />
        <el-table-column prop="os" label="操作系统" width="120" />
        <el-table-column prop="status" label="登录状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="failureReason" label="失败原因" width="150" show-overflow-tooltip />
        <el-table-column prop="loginTime" label="登录时间" width="180" />
        <el-table-column prop="logoutTime" label="登出时间" width="180" />
        <el-table-column prop="sessionDuration" label="会话时长(秒)" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'h5:user:login-log:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'h5:user:login-log:delete'"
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
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">{{ viewData.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ viewData.username }}</el-descriptions-item>
        <el-descriptions-item label="登录账号">{{ viewData.account }}</el-descriptions-item>
        <el-descriptions-item label="登录方式">
          <el-tag v-if="viewData.loginType === 'username'" type="info">用户名</el-tag>
          <el-tag v-else-if="viewData.loginType === 'email'" type="success">邮箱</el-tag>
          <el-tag v-else-if="viewData.loginType === 'phone'" type="warning">手机号</el-tag>
          <span v-else>{{ viewData.loginType }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="登录IP">{{ viewData.loginIp }}</el-descriptions-item>
        <el-descriptions-item label="登录地点">{{ viewData.loginLocation || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="设备类型">{{ viewData.deviceType || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ viewData.browser || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ viewData.os || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="登录状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="失败原因" v-if="viewData.status === 0">
          {{ viewData.failureReason || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="登录时间">{{ viewData.loginTime }}</el-descriptions-item>
        <el-descriptions-item label="登出时间">{{ viewData.logoutTime || '未登出' }}</el-descriptions-item>
        <el-descriptions-item label="会话时长(秒)">{{ viewData.sessionDuration || 0 }}</el-descriptions-item>
        <el-descriptions-item label="用户代理" :span="2">
          <pre style="max-height: 100px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ viewData.userAgent || '无' }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ viewData.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ viewData.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete } from '@element-plus/icons-vue'
import {
  getH5UserLoginLogList,
  getH5UserLoginLogById,
  deleteH5UserLoginLog,
  batchDeleteH5UserLoginLogs,
  cleanH5UserLoginLogs
} from '@/api/h5UserLoginLog'

// 搜索表单
const searchForm = reactive({
  userId: null,
  username: '',
  account: '',
  loginType: '',
  status: null,
  startTime: null,
  endTime: null
})

// 日期范围
const dateRange = ref(null)

// 表格数据
const tableData = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const viewDialogVisible = ref(false)
const viewData = ref({})

// 日期范围改变
const handleDateRangeChange = (val) => {
  if (val && val.length === 2) {
    searchForm.startTime = val[0]
    searchForm.endTime = val[1]
  } else {
    searchForm.startTime = null
    searchForm.endTime = null
  }
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      userId: searchForm.userId || undefined,
      username: searchForm.username || undefined,
      account: searchForm.account || undefined,
      loginType: searchForm.loginType || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      startTime: searchForm.startTime || undefined,
      endTime: searchForm.endTime || undefined
    }
    const res = await getH5UserLoginLogList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.userId = null
  searchForm.username = ''
  searchForm.account = ''
  searchForm.loginType = ''
  searchForm.status = null
  searchForm.startTime = null
  searchForm.endTime = null
  dateRange.value = null
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNo = 1
  fetchData()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.pageNo = page
  fetchData()
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getH5UserLoginLogById(row.id)
    if (res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败：' + error.message)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该登录日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteH5UserLoginLog(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {})
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchDeleteH5UserLoginLogs(ids)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedRows.value = []
        fetchData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {})
}

// 快速清理
const handleQuickClean = (days) => {
  ElMessageBox.confirm(`确定要清理 ${days} 天前的登录日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await cleanH5UserLoginLogs(days)
      if (res.code === 200) {
        ElMessage.success('清理成功')
        fetchData()
      } else {
        ElMessage.error(res.message || '清理失败')
      }
    } catch (error) {
      ElMessage.error('清理失败：' + error.message)
    }
  }).catch(() => {})
}

// 初始化
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.h5-login-log-management {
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

