<template>
  <div class="slow-sql-log-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>慢SQL日志管理</span>
          <div>
            <el-button 
              v-permission="'system:log:delete'"
              type="danger" 
              :icon="Delete" 
              @click="handleBatchDelete"
              :disabled="selectedRows.length === 0"
            >
              批量删除
            </el-button>
            <el-button 
              v-permission="'system:log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(7)"
            >
              清理7天前
            </el-button>
            <el-button 
              v-permission="'system:log:delete'"
              type="warning" 
              :icon="Delete" 
              @click="handleQuickClean(30)"
            >
              清理30天前
            </el-button>
            <el-button 
              v-permission="'system:log:delete'"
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
        <el-form-item label="最小执行时间(ms)">
          <el-input-number v-model="searchForm.minExecutionTime" :min="0" placeholder="请输入最小执行时间" clearable />
        </el-form-item>
        <el-form-item label="Mapper方法">
          <el-input v-model="searchForm.mapperMethod" placeholder="请输入Mapper方法" clearable />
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
        <el-table-column prop="executionTime" label="执行时间(ms)" width="120" sortable>
          <template #default="{ row }">
            <el-tag :type="row.executionTime > 1000 ? 'danger' : row.executionTime > 500 ? 'warning' : 'success'">
              {{ row.executionTime }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="slowSqlThreshold" label="阈值(ms)" width="100" />
        <el-table-column prop="mapperMethod" label="Mapper方法" width="300" show-overflow-tooltip />
        <el-table-column prop="executionTimeFormatted" label="格式化时间" width="150" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:log:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'system:log:delete'"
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
      title="慢SQL日志详情"
      width="900px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="执行时间(ms)">
          <el-tag :type="viewData.executionTime > 1000 ? 'danger' : viewData.executionTime > 500 ? 'warning' : 'success'">
            {{ viewData.executionTime }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="阈值(ms)">{{ viewData.slowSqlThreshold }}</el-descriptions-item>
        <el-descriptions-item label="Mapper方法">{{ viewData.mapperMethod }}</el-descriptions-item>
        <el-descriptions-item label="格式化时间">{{ viewData.executionTimeFormatted }}</el-descriptions-item>
        <el-descriptions-item label="SQL语句">
          <pre style="max-height: 200px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ viewData.sql }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="SQL参数">
          <pre style="max-height: 200px; overflow: auto; background: #f5f5f5; padding: 10px; border-radius: 4px;">{{ viewData.params || '无' }}</pre>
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
  getSlowSqlLogList,
  getSlowSqlLogById,
  deleteSlowSqlLog,
  batchDeleteSlowSqlLogs,
  cleanSlowSqlLogs
} from '@/api/slowSqlLog'

// 搜索表单
const searchForm = reactive({
  minExecutionTime: null,
  mapperMethod: ''
})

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

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      minExecutionTime: searchForm.minExecutionTime || undefined,
      mapperMethod: searchForm.mapperMethod || undefined
    }
    const res = await getSlowSqlLogList(params)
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
  searchForm.minExecutionTime = null
  searchForm.mapperMethod = ''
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
    const res = await getSlowSqlLogById(row.id)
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
  ElMessageBox.confirm('确定要删除该慢SQL日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteSlowSqlLog(row.id)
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
      const res = await batchDeleteSlowSqlLogs(ids)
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
  ElMessageBox.confirm(`确定要清理 ${days} 天前的慢SQL日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await cleanSlowSqlLogs(days)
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
.slow-sql-log-management {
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

