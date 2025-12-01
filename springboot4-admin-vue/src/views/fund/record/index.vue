<template>
  <div class="fund-record">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资金记录</span>
          <el-button 
            v-permission="'fund:record:export'"
            type="primary" 
            :icon="Download" 
            @click="handleExport"
            :loading="exporting"
          >
            导出记录
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model.number="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="资金类型ID">
          <el-input v-model.number="searchForm.fundTypeId" placeholder="请输入资金类型ID" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="请选择操作类型" clearable>
            <el-option label="充值" value="recharge" />
            <el-option label="提现" value="withdraw" />
            <el-option label="划转" value="transfer" />
            <el-option label="冻结" value="freeze" />
            <el-option label="解冻" value="unfreeze" />
            <el-option label="消费" value="consume" />
            <el-option label="赠送" value="gift" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="记录时间">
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

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="recordNo" label="记录编号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="fundTypeId" label="资金类型ID" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getOperationTypeTag(row.operationType)">
              {{ getOperationTypeName(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column prop="balanceBefore" label="操作前余额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.balanceBefore) }}
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="操作后余额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.balanceAfter) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'">
              {{ row.status === 1 ? '成功' : row.status === 2 ? '失败' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="businessType" label="业务类型" width="120" />
        <el-table-column prop="businessId" label="业务ID" width="150" />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="recordTime" label="记录时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pageParam.pageNo"
        v-model:page-size="pageParam.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="资金记录详情" width="800px">
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="记录编号">{{ currentRow.recordNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentRow.userId }}</el-descriptions-item>
        <el-descriptions-item label="资金类型ID">{{ currentRow.fundTypeId }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">
          <el-tag :type="getOperationTypeTag(currentRow.operationType)">
            {{ getOperationTypeName(currentRow.operationType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="金额">{{ formatAmount(currentRow.amount) }}</el-descriptions-item>
        <el-descriptions-item label="操作前余额">{{ formatAmount(currentRow.balanceBefore) }}</el-descriptions-item>
        <el-descriptions-item label="操作后余额">{{ formatAmount(currentRow.balanceAfter) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRow.status === 1 ? 'success' : currentRow.status === 2 ? 'danger' : 'warning'">
            {{ currentRow.status === 1 ? '成功' : currentRow.status === 2 ? '失败' : '待处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ currentRow.businessType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="业务ID">{{ currentRow.businessId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentRow.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="追踪ID">{{ currentRow.traceId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="记录时间">{{ formatDateTime(currentRow.recordTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, View, Download } from '@element-plus/icons-vue'
import { getFundRecordList, exportFundRecord } from '@/api/fundRecord'

const loading = ref(false)
const exporting = ref(false)
const viewDialogVisible = ref(false)
const currentRow = ref(null)
const tableData = ref([])
const total = ref(0)
const dateRange = ref(null)

const pageParam = reactive({
  pageNo: 1,
  pageSize: 10
})

const searchForm = reactive({
  userId: null,
  fundTypeId: null,
  operationType: '',
  status: null,
  startTime: null,
  endTime: null
})

const handleDateRangeChange = (dates) => {
  if (dates && dates.length === 2) {
    searchForm.startTime = dates[0]
    searchForm.endTime = dates[1]
  } else {
    searchForm.startTime = null
    searchForm.endTime = null
  }
}

const handleSearch = () => {
  pageParam.pageNo = 1
  fetchData()
}

const handleReset = () => {
  Object.assign(searchForm, {
    userId: null,
    fundTypeId: null,
    operationType: '',
    status: null,
    startTime: null,
    endTime: null
  })
  dateRange.value = null
  pageParam.pageNo = 1
  fetchData()
}

const handleSizeChange = () => {
  fetchData()
}

const handlePageChange = () => {
  fetchData()
}

const handleView = (row) => {
  currentRow.value = row
  viewDialogVisible.value = true
}

const handleExport = async () => {
  exporting.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: 1,
      pageSize: 10000 // 导出所有数据
    }
    const res = await exportFundRecord(params)
    // 创建下载链接
    const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `资金记录_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败：' + (error.message || '未知错误'))
  } finally {
    exporting.value = false
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      ...pageParam
    }
    const res = await getFundRecordList(params)
    if (res.code === 0 || res.code === 200) {
      tableData.value = res.data?.list || res.data?.records || []
      total.value = res.data?.total || 0
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (error) {
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const getOperationTypeName = (type) => {
  const typeMap = {
    recharge: '充值',
    withdraw: '提现',
    transfer: '划转',
    freeze: '冻结',
    unfreeze: '解冻',
    consume: '消费',
    gift: '赠送'
  }
  return typeMap[type] || type
}

const getOperationTypeTag = (type) => {
  const tagMap = {
    recharge: 'success',
    withdraw: 'warning',
    transfer: 'info',
    freeze: 'danger',
    unfreeze: 'success',
    consume: 'warning',
    gift: 'info'
  }
  return tagMap[type] || ''
}

const formatAmount = (amount) => {
  if (amount == null) return '-'
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 8
  }).format(amount)
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.fund-record {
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

