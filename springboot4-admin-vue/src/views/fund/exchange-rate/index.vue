<template>
  <div class="exchange-rate-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>汇率管理</span>
          <el-button 
            v-permission="'fund:exchange-rate:edit'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增汇率
          </el-button>
          <el-button 
            v-permission="'fund:exchange-rate:edit'"
            type="success" 
            :icon="Refresh" 
            @click="handleUpdateFromApi"
          >
            从API更新
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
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

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="fromFundTypeId" label="源资金类型ID" width="150" />
        <el-table-column prop="toFundTypeId" label="目标资金类型ID" width="150" />
        <el-table-column prop="rate" label="汇率" width="150">
          <template #default="{ row }">
            {{ formatAmount(row.rate) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateSource" label="更新来源" width="120">
          <template #default="{ row }">
            <el-tag :type="row.updateSource === 'manual' ? 'info' : 'success'">
              {{ row.updateSource === 'manual' ? '手动' : 'API' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'fund:exchange-rate:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="primary" 
              link 
              :icon="View" 
              @click="handleViewHistory(row)"
            >
              历史
            </el-button>
            <el-button 
              type="primary" 
              link 
              :icon="DataAnalysis" 
              @click="handleCalculate(row)"
            >
              计算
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

    <!-- 编辑汇率对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      :title="isEdit ? '编辑汇率' : '新增汇率'"
      width="500px"
    >
      <el-form :model="formData" label-width="140px">
        <el-form-item label="源资金类型ID" required>
          <el-input-number v-model.number="formData.fromFundTypeId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="目标资金类型ID" required>
          <el-input-number v-model.number="formData.toFundTypeId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="汇率" required>
          <el-input-number v-model="formData.rate" :precision="8" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 历史记录对话框 -->
    <el-dialog
      v-model="historyDialogVisible"
      title="汇率历史"
      width="700px"
    >
      <el-table :data="historyData" border>
        <el-table-column prop="oldRate" label="旧汇率" width="120">
          <template #default="{ row }">
            {{ row.oldRate ? formatAmount(row.oldRate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="newRate" label="新汇率" width="120">
          <template #default="{ row }">
            {{ formatAmount(row.newRate) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateSource" label="更新来源" width="100">
          <template #default="{ row }">
            <el-tag :type="row.updateSource === 'manual' ? 'info' : 'success'">
              {{ row.updateSource === 'manual' ? '手动' : 'API' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorId" label="操作人ID" width="100" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
      </el-table>
    </el-dialog>

    <!-- 计算对话框 -->
    <el-dialog
      v-model="calculateDialogVisible"
      title="汇率计算"
      width="500px"
    >
      <el-form :model="calculateForm" label-width="140px">
        <el-form-item label="源金额" required>
          <el-input-number v-model="calculateForm.fromAmount" :precision="8" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="源资金类型ID">
          <el-input-number v-model.number="calculateForm.fromFundTypeId" :min="1" style="width: 100%" disabled />
        </el-form-item>
        <el-form-item label="目标资金类型ID">
          <el-input-number v-model.number="calculateForm.toFundTypeId" :min="1" style="width: 100%" disabled />
        </el-form-item>
        <el-form-item label="汇率">
          <el-input :value="formatAmount(calculateForm.rate)" disabled />
        </el-form-item>
        <el-form-item label="目标金额">
          <el-input :value="formatAmount(calculateForm.toAmount)" disabled />
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, View, DataAnalysis } from '@element-plus/icons-vue'
import { getExchangeRateList, setExchangeRate, updateExchangeRateFromApi, getExchangeRateHistory, calculateAmount } from '@/api/fundExchangeRate'

const loading = ref(false)
const editDialogVisible = ref(false)
const historyDialogVisible = ref(false)
const calculateDialogVisible = ref(false)
const isEdit = ref(false)

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const historyData = ref([])

const formData = reactive({
  fromFundTypeId: null,
  toFundTypeId: null,
  rate: null,
  remark: ''
})

const calculateForm = reactive({
  fromAmount: null,
  fromFundTypeId: null,
  toFundTypeId: null,
  rate: null,
  toAmount: null
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getExchangeRateList(params)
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
  searchForm.status = null
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    fromFundTypeId: null,
    toFundTypeId: null,
    rate: null,
    remark: ''
  })
  editDialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, {
    fromFundTypeId: row.fromFundTypeId,
    toFundTypeId: row.toFundTypeId,
    rate: row.rate,
    remark: ''
  })
  editDialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (!formData.fromFundTypeId || !formData.toFundTypeId || !formData.rate) {
      ElMessage.warning('请填写完整信息')
      return
    }
    await setExchangeRate(formData)
    ElMessage.success('操作成功')
    editDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleUpdateFromApi = async () => {
  try {
    await ElMessageBox.confirm('确定要从API更新汇率吗？', '提示', {
      type: 'warning'
    })
    const res = await updateExchangeRateFromApi()
    if (res.code === 0 || res.code === 200) {
      ElMessage.success(`更新成功，共更新 ${res.data.updatedCount || 0} 条汇率`)
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新失败:', error)
    }
  }
}

const handleViewHistory = async (row) => {
  try {
    const res = await getExchangeRateHistory(row.id)
    if (res.code === 0 || res.code === 200) {
      historyData.value = res.data || []
      historyDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取历史失败:', error)
  }
}

const handleCalculate = async (row) => {
  Object.assign(calculateForm, {
    fromAmount: null,
    fromFundTypeId: row.fromFundTypeId,
    toFundTypeId: row.toFundTypeId,
    rate: row.rate,
    toAmount: null
  })
  calculateDialogVisible.value = true
}

watch(() => calculateForm.fromAmount, async (newVal) => {
  if (newVal && calculateForm.fromFundTypeId && calculateForm.toFundTypeId) {
    try {
      const res = await calculateAmount(newVal, calculateForm.fromFundTypeId, calculateForm.toFundTypeId)
      if (res.code === 0 || res.code === 200) {
        calculateForm.toAmount = res.data.toAmount
      }
    } catch (error) {
      console.error('计算失败:', error)
    }
  }
})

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
.exchange-rate-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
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

