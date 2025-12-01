<template>
  <div class="fund-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资金配置管理</span>
        </div>
      </template>

      <!-- 分类Tab -->
      <el-tabs v-model="activeCategory" @tab-change="handleCategoryChange">
        <el-tab-pane label="划转配置" name="transfer">
          <ConfigContent 
            :category="activeCategory" 
            :fund-types="fundTypes"
            @refresh="handleRefresh"
          />
        </el-tab-pane>
        <el-tab-pane label="充值配置" name="recharge">
          <ConfigContent 
            :category="activeCategory" 
            :fund-types="fundTypes"
            @refresh="handleRefresh"
          />
        </el-tab-pane>
        <el-tab-pane label="提现配置" name="withdraw">
          <ConfigContent 
            :category="activeCategory" 
            :fund-types="fundTypes"
            @refresh="handleRefresh"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ConfigContent from './components/ConfigContent.vue'
import { getFundTypeConfigList } from '@/api/fundTypeConfig'

const activeCategory = ref('transfer')
const fundTypes = ref([])

// 加载币种列表
const loadFundTypes = async () => {
  try {
    const res = await getFundTypeConfigList({ pageNo: 1, pageSize: 1000 })
    if (res.code === 0 || res.code === 200) {
      fundTypes.value = res.data?.list || res.data?.records || []
    }
  } catch (error) {
    console.error('加载币种列表失败:', error)
  }
}

const handleCategoryChange = () => {
  // Tab切换时刷新数据
  handleRefresh()
}

const handleRefresh = () => {
  // 刷新数据（由子组件处理）
}

onMounted(() => {
  loadFundTypes()
})
</script>

<style scoped>
.fund-config {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

