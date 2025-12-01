<template>
  <div class="login-risk-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>登录风险记录管理</span>
          <div>
            <el-button 
              v-permission="'system:risk-log:delete'"
              type="danger" 
              :icon="Delete" 
              @click="handleBatchDelete"
              :disabled="selectedRows.length === 0"
            >
              批量删除
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="searchForm.userType" placeholder="请选择" clearable>
            <el-option label="后台管理员" value="admin" />
            <el-option label="H5用户" value="h5" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险类型">
          <el-select v-model="searchForm.riskType" placeholder="请选择" clearable>
            <el-option label="频繁失败" value="failed_count" />
            <el-option label="IP异常" value="ip_anomaly" />
            <el-option label="异地登录" value="location_anomaly" />
            <el-option label="设备异常" value="device_anomaly" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="searchForm.riskLevel" placeholder="请选择" clearable>
            <el-option label="低风险" :value="1" />
            <el-option label="中风险" :value="2" />
            <el-option label="高风险" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="searchForm.handleStatus" placeholder="请选择" clearable>
            <el-option label="未处理" :value="0" />
            <el-option label="已处理" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 风险记录表格 -->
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
        <el-table-column prop="userType" label="用户类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.userType === 'admin' ? 'primary' : 'success'">
              {{ row.userType === 'admin' ? '后台管理员' : 'H5用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskType" label="风险类型" width="120">
          <template #default="{ row }">
            {{ getRiskTypeText(row.riskType) }}
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="row.riskLevel === 1 ? 'info' : row.riskLevel === 2 ? 'warning' : 'danger'"
            >
              {{ getRiskLevelText(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="location" label="地理位置" width="180" show-overflow-tooltip />
        <el-table-column prop="handleStatus" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.handleStatus === 1 ? 'success' : 'warning'">
              {{ row.handleStatus === 1 ? '已处理' : '未处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="120" />
        <el-table-column prop="handleTime" label="处理时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:risk-log:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-if="row.handleStatus === 0"
              v-permission="'system:risk-log:handle'"
              type="success" 
              link 
              :icon="Check" 
              @click="handleRiskLog(row)"
            >
              处理
            </el-button>
            <el-button 
              v-permission="'system:risk-log:delete'"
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
      title="风险记录详情"
      width="900px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ viewData.username || '无' }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">
          <el-tag :type="viewData.userType === 'admin' ? 'primary' : 'success'">
            {{ viewData.userType === 'admin' ? '后台管理员' : 'H5用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="风险类型">{{ getRiskTypeText(viewData.riskType) }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag 
            :type="viewData.riskLevel === 1 ? 'info' : viewData.riskLevel === 2 ? 'warning' : 'danger'"
          >
            {{ getRiskLevelText(viewData.riskLevel) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ viewData.ip || '无' }}</el-descriptions-item>
        <el-descriptions-item label="地理位置">{{ viewData.location || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="设备信息">
          <pre style="max-height: 150px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ formatJson(viewData.deviceInfo) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="风险详情">
          <pre style="max-height: 200px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ formatJson(viewData.riskDetail) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="viewData.handleStatus === 1 ? 'success' : 'warning'">
            {{ viewData.handleStatus === 1 ? '已处理' : '未处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ viewData.handler || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ viewData.handleTime || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注">{{ viewData.handleRemark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处理风险记录对话框 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理风险记录"
      width="600px"
    >
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理备注">
          <el-input
            v-model="handleForm.handleRemark"
            type="textarea"
            :rows="4"
            placeholder="请输入处理备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete, Check } from '@element-plus/icons-vue'
import {
  getRiskLogList,
  getRiskLogById,
  handleRiskLog,
  deleteRiskLog,
  batchDeleteRiskLogs
} from '@/api/loginRiskLog'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const viewDialogVisible = ref(false)
const viewData = ref({})
const handleDialogVisible = ref(false)
const handleForm = reactive({
  id: null,
  handleRemark: ''
})

// 搜索表单
const searchForm = reactive({
  username: '',
  userType: '',
  riskType: '',
  riskLevel: null,
  handleStatus: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 20,
  total: 0
})

// 获取风险类型文本
const getRiskTypeText = (type) => {
  const map = {
    'failed_count': '频繁失败',
    'ip_anomaly': 'IP异常',
    'location_anomaly': '异地登录',
    'device_anomaly': '设备异常'
  }
  return map[type] || type || '未知'
}

// 获取风险等级文本
const getRiskLevelText = (level) => {
  const map = {
    1: '低风险',
    2: '中风险',
    3: '高风险'
  }
  return map[level] || '未知'
}

// 格式化JSON
const formatJson = (jsonStr) => {
  if (!jsonStr) return '无'
  try {
    const obj = JSON.parse(jsonStr)
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return jsonStr
  }
}

// 获取风险记录列表
const fetchLogList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await getRiskLogList(params)
    if (response.code === 200) {
      tableData.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取风险记录列表失败')
    }
  } catch (error) {
    console.error('获取风险记录列表失败:', error)
    ElMessage.error('获取风险记录列表失败')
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
    userType: '',
    riskType: '',
    riskLevel: null,
    handleStatus: null
  })
  handleSearch()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 查看详情
const handleView = async (row) => {
  try {
    const response = await getRiskLogById(row.id)
    if (response.code === 200) {
      viewData.value = response.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 处理风险记录
const handleRiskLog = (row) => {
  handleForm.id = row.id
  handleForm.handleRemark = ''
  handleDialogVisible.value = true
}

// 确认处理
const confirmHandle = async () => {
  try {
    await handleRiskLog(handleForm.id, { handleRemark: handleForm.handleRemark })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    fetchLogList()
  } catch (error) {
    console.error('处理失败:', error)
    ElMessage.error('处理失败')
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条风险记录吗？', '提示', {
      type: 'warning'
    })
    await deleteRiskLog(row.id)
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
    ElMessage.warning('请选择要删除的风险记录')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条风险记录吗？`, '提示', {
      type: 'warning'
    })
    const ids = selectedRows.value.map(row => row.id)
    await batchDeleteRiskLogs(ids)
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
.login-risk-management {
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

