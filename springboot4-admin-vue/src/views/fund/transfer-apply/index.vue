<template>
  <div class="transfer-apply-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资金划转申请管理</span>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model.number="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="applyNo" label="申请编号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="fromFundTypeId" label="源资金类型" width="120" />
        <el-table-column prop="toFundTypeId" label="目标资金类型" width="120" />
        <el-table-column prop="fromAmount" label="源金额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.fromAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="toAmount" label="目标金额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.toAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="exchangeRate" label="汇率" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.exchangeRate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0"
              v-permission="'fund:transfer:audit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleAudit(row)"
            >
              审核
            </el-button>
            <el-button 
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              查看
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

    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditDialogVisible"
      title="审核划转申请"
      width="500px"
    >
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="申请编号">
          <el-input v-model="auditForm.applyNo" disabled />
        </el-form-item>
        <el-form-item label="源金额">
          <el-input :value="formatAmount(auditForm.fromAmount)" disabled />
        </el-form-item>
        <el-form-item label="目标金额">
          <el-input :value="formatAmount(auditForm.toAmount)" disabled />
        </el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuditSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="划转申请详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请编号">{{ currentRow?.applyNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentRow?.userId }}</el-descriptions-item>
        <el-descriptions-item label="源资金类型ID">{{ currentRow?.fromFundTypeId }}</el-descriptions-item>
        <el-descriptions-item label="目标资金类型ID">{{ currentRow?.toFundTypeId }}</el-descriptions-item>
        <el-descriptions-item label="源金额">{{ formatAmount(currentRow?.fromAmount) }}</el-descriptions-item>
        <el-descriptions-item label="目标金额">{{ formatAmount(currentRow?.toAmount) }}</el-descriptions-item>
        <el-descriptions-item label="汇率">{{ formatAmount(currentRow?.exchangeRate) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRow?.status)">
            {{ getStatusText(currentRow?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentRow?.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentRow?.auditTime }}</el-descriptions-item>
        <el-descriptions-item label="审核人ID">{{ currentRow?.auditorId }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ currentRow?.auditRemark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Edit, View } from '@element-plus/icons-vue'
import { getTransferApplyList, auditTransferApply } from '@/api/fundTransferApply'

const loading = ref(false)
const auditDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const currentRow = ref(null)

const searchForm = reactive({
  userId: null,
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const auditForm = reactive({
  id: null,
  applyNo: '',
  fromAmount: null,
  toAmount: null,
  approved: true,
  auditRemark: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getTransferApplyList(params)
    if (res.code === 0 || res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  fetchData()
}

const handleReset = () => {
  searchForm.userId = null
  searchForm.status = null
  handleSearch()
}

const handleAudit = (row) => {
  currentRow.value = row
  auditForm.id = row.id
  auditForm.applyNo = row.applyNo
  auditForm.fromAmount = row.fromAmount
  auditForm.toAmount = row.toAmount
  auditForm.approved = true
  auditForm.auditRemark = ''
  auditDialogVisible.value = true
}

const handleAuditSubmit = async () => {
  try {
    await auditTransferApply(auditForm.id, {
      approved: auditForm.approved,
      auditRemark: auditForm.auditRemark
    })
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

const handleView = (row) => {
  currentRow.value = row
  viewDialogVisible.value = true
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

const formatAmount = (amount) => {
  if (!amount) return '0.00000000'
  return parseFloat(amount).toFixed(8)
}

const handleSizeChange = () => {
  fetchData()
}

const handlePageChange = () => {
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.transfer-apply-management {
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

