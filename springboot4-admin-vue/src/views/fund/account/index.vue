<template>
  <div class="user-fund-account">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户资金账户</span>
          <el-button 
            v-permission="'fund:account:gift'"
            type="primary" 
            :icon="Plus" 
            @click="handleGift"
          >
            赠送资金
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
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="fundTypeId" label="资金类型ID" width="120" />
        <el-table-column prop="availableAmount" label="可用金额" width="150">
          <template #default="{ row }">
            {{ formatAmount(row.availableAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="frozenAmount" label="冻结金额" width="150">
          <template #default="{ row }">
            {{ formatAmount(row.frozenAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="总金额" width="150">
          <template #default="{ row }">
            {{ formatAmount((parseFloat(row.availableAmount || 0) + parseFloat(row.frozenAmount || 0))) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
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

    <!-- 赠送资金对话框 -->
    <el-dialog
      v-model="giftDialogVisible"
      title="赠送资金"
      width="500px"
    >
      <el-form :model="giftForm" label-width="120px">
        <el-form-item label="赠送人ID（可选）">
          <el-input v-model.number="giftForm.fromUserId" placeholder="留空表示系统赠送" clearable />
        </el-form-item>
        <el-form-item label="接收人ID" required>
          <el-input v-model.number="giftForm.toUserId" placeholder="请输入接收人ID" />
        </el-form-item>
        <el-form-item label="资金类型ID" required>
          <el-input v-model.number="giftForm.fundTypeId" placeholder="请输入资金类型ID" />
        </el-form-item>
        <el-form-item label="赠送金额" required>
          <el-input-number v-model="giftForm.amount" :precision="8" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="giftForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="giftDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGiftSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getUserFundAccountList, giftFund } from '@/api/userFundAccount'

const loading = ref(false)
const giftDialogVisible = ref(false)

const searchForm = reactive({
  userId: null,
  fundTypeId: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const giftForm = reactive({
  fromUserId: null,
  toUserId: null,
  fundTypeId: null,
  amount: null,
  description: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getUserFundAccountList(params)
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
  searchForm.fundTypeId = null
  handleSearch()
}

const handleGift = () => {
  Object.assign(giftForm, {
    fromUserId: null,
    toUserId: null,
    fundTypeId: null,
    amount: null,
    description: ''
  })
  giftDialogVisible.value = true
}

const handleGiftSubmit = async () => {
  try {
    if (!giftForm.toUserId || !giftForm.fundTypeId || !giftForm.amount) {
      ElMessage.warning('请填写完整信息')
      return
    }
    await giftFund(giftForm)
    ElMessage.success('赠送成功')
    giftDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('赠送失败:', error)
  }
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
.user-fund-account {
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

