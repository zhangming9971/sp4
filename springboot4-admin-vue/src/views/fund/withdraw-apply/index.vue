<template>
  <div class="withdraw-apply-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>提现申请管理</span>
        </div>
      </template>

      <!-- 统计卡片 -->
      <el-collapse v-model="statisticsCollapse" class="statistics-collapse">
        <el-collapse-item name="statistics">
          <template #title>
            <span style="font-weight: bold;">统计信息</span>
          </template>
          <div v-if="statistics" class="statistics-cards">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="总金额" :value="statistics.totalAmount || 0" :precision="2" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="总笔数" :value="statistics.totalCount || 0" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="今日金额" :value="statistics.todayAmount || 0" :precision="2" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="今日笔数" :value="statistics.todayCount || 0" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="12">
                <el-card shadow="hover">
                  <el-statistic title="本月金额" :value="statistics.monthAmount || 0" :precision="2" />
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="hover">
                  <el-statistic title="本月笔数" :value="statistics.monthCount || 0" />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-collapse-item>
      </el-collapse>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model.number="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="资金类型">
          <el-input v-model.number="searchForm.fundTypeId" placeholder="请输入资金类型ID" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已完成" :value="3" />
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
        <el-table-column prop="fundTypeId" label="资金类型ID" width="120" />
        <el-table-column prop="amount" label="提现金额" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column prop="withdrawMethod" label="提现方式" width="120" />
        <el-table-column prop="withdrawAccount" label="提现账户" width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorId" label="审核人ID" width="100" />
        <el-table-column prop="auditTime" label="审核时间" width="180" />
        <el-table-column prop="applyTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0"
              v-permission="'fund:withdraw:audit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleAudit(row)"
            >
              审核
            </el-button>
            <el-button 
              v-if="row.status === 1"
              v-permission="'fund:withdraw:complete'"
              type="success" 
              link 
              :icon="Check" 
              @click="handleComplete(row)"
            >
              完成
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
      title="审核提现申请"
      width="500px"
    >
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="申请编号">
          <el-input v-model="auditForm.applyNo" disabled />
        </el-form-item>
        <el-form-item label="提现金额">
          <el-input :value="formatAmount(auditForm.amount)" disabled />
        </el-form-item>
        <el-form-item label="手续费" v-if="auditForm.fee">
          <el-input :value="formatAmount(auditForm.fee)" disabled />
          <span class="ml-2 text-gray-500">（需扣除总额：{{ formatAmount(auditForm.totalAmount) }}）</span>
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
      title="提现申请详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请编号">{{ currentRow?.applyNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentRow?.userId }}</el-descriptions-item>
        <el-descriptions-item label="资金类型ID">{{ currentRow?.fundTypeId }}</el-descriptions-item>
        <el-descriptions-item label="提现金额">{{ formatAmount(currentRow?.amount) }}</el-descriptions-item>
        <el-descriptions-item label="提现方式">{{ currentRow?.withdrawMethod }}</el-descriptions-item>
        <el-descriptions-item label="提现账户">{{ currentRow?.withdrawAccount }}</el-descriptions-item>
        <el-descriptions-item label="手续费" v-if="currentRow?.fee">
          {{ formatAmount(currentRow.fee) }}（需扣除总额：{{ formatAmount(currentRow.totalAmount) }}）
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRow?.status)">
            {{ getStatusText(currentRow?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentRow?.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentRow?.auditTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentRow?.completeTime }}</el-descriptions-item>
        <el-descriptions-item label="审核人ID">{{ currentRow?.auditorId }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ currentRow?.auditRemark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, View, Check } from '@element-plus/icons-vue'
import { getWithdrawApplyList, auditWithdrawApply, completeWithdrawApply, getWithdrawStatistics } from '@/api/fundWithdrawApply'
import { calculateWithdrawFee } from '@/api/fundFee'

const loading = ref(false)
const statisticsCollapse = ref([])
const auditDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const currentRow = ref(null)

// 计算手续费并更新详情
const calculateFeeForRow = async (row) => {
  if (!row || !row.fundTypeId || !row.amount) return
  
  try {
    const feeRes = await calculateWithdrawFee(row.fundTypeId, row.amount)
    if (feeRes.code === 0 || feeRes.code === 200) {
      row.fee = feeRes.data.fee
      row.totalAmount = feeRes.data.totalAmount
    }
  } catch (error) {
    console.error('计算手续费失败:', error)
  }
}

const searchForm = reactive({
  userId: null,
  fundTypeId: null,
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const statistics = ref(null)

const auditForm = reactive({
  id: null,
  applyNo: '',
  amount: null,
  fee: null,
  totalAmount: null,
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
    const res = await getWithdrawApplyList(params)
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

const fetchStatistics = async () => {
  try {
    const params = { ...searchForm }
    const res = await getWithdrawStatistics(params)
    if (res.code === 0 || res.code === 200) {
      statistics.value = res.data
    }
  } catch (error) {
    console.error('获取统计信息失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  fetchData()
  fetchStatistics()
}

const handleReset = () => {
  searchForm.userId = null
  searchForm.fundTypeId = null
  searchForm.status = null
  handleSearch()
}

const handleAudit = async (row) => {
  currentRow.value = row
  auditForm.id = row.id
  auditForm.applyNo = row.applyNo
  auditForm.amount = row.amount
  auditForm.approved = true
  auditForm.auditRemark = ''
  
  // 计算手续费
  try {
    const feeRes = await calculateWithdrawFee(row.fundTypeId, row.amount)
    if (feeRes.code === 0 || feeRes.code === 200) {
      auditForm.fee = feeRes.data.fee
      auditForm.totalAmount = feeRes.data.totalAmount
    } else {
      auditForm.fee = null
      auditForm.totalAmount = row.amount
    }
  } catch (error) {
    console.error('计算手续费失败:', error)
    auditForm.fee = null
    auditForm.totalAmount = row.amount
  }
  
  auditDialogVisible.value = true
}

const handleAuditSubmit = async () => {
  try {
    await auditWithdrawApply(auditForm.id, {
      approved: auditForm.approved,
      auditRemark: auditForm.auditRemark
    })
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    fetchData()
    fetchStatistics()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要标记该提现申请为已完成吗？', '提示', {
      type: 'warning'
    })
    await completeWithdrawApply(row.id)
    ElMessage.success('操作成功')
    fetchData()
    fetchStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleView = async (row) => {
  currentRow.value = row
  await calculateFeeForRow(currentRow.value)
  viewDialogVisible.value = true
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已完成' }
  return map[status] || '未知'
}

const formatAmount = (amount) => {
  if (!amount) return '0.00'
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
  fetchStatistics()
})
</script>

<style scoped>
.withdraw-apply-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistics-collapse {
  margin-bottom: 20px;
}

.statistics-cards {
  padding: 10px 0;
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

