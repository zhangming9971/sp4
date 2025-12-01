<template>
  <div class="cache-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>缓存管理</span>
          <el-button 
            v-permission="'system:cache:delete'"
            type="danger" 
            size="small"
            @click="handleClearAll"
          >
            清空所有缓存
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：缓存列表 -->
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>缓存列表</span>
                <el-button 
                  type="primary" 
                  size="small" 
                  :icon="Refresh"
                  @click="fetchCacheNames"
                >
                  刷新
                </el-button>
              </div>
            </template>
            <el-scrollbar height="600px">
              <el-menu
                v-model:default-active="activeCacheName"
                @select="handleCacheSelect"
              >
                <el-menu-item 
                  v-for="cacheName in cacheNames" 
                  :key="cacheName"
                  :index="cacheName"
                >
                  <span>{{ cacheName }}</span>
                </el-menu-item>
              </el-menu>
            </el-scrollbar>
          </el-card>
        </el-col>

        <!-- 右侧：缓存详情 -->
        <el-col :span="18">
          <el-card v-if="activeCacheName" shadow="hover">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>缓存详情：{{ activeCacheName }}</span>
                <div>
                  <el-button 
                    v-permission="'system:cache:delete'"
                    type="danger" 
                    size="small"
                    @click="handleClearCache"
                  >
                    清空此缓存
                  </el-button>
                  <el-button 
                    type="primary" 
                    size="small" 
                    :icon="Refresh"
                    @click="fetchCacheData"
                  >
                    刷新
                  </el-button>
                </div>
              </div>
            </template>

            <!-- 统计信息 -->
            <div v-if="cacheStats" class="stats-section">
              <el-descriptions title="统计信息" :column="3" border>
                <el-descriptions-item label="缓存大小">
                  {{ cacheStats.size !== undefined && cacheStats.size >= 0 ? cacheStats.size : '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="命中次数">
                  {{ cacheStats.hitCount || 0 }}
                </el-descriptions-item>
                <el-descriptions-item label="未命中次数">
                  {{ cacheStats.missCount || 0 }}
                </el-descriptions-item>
                <el-descriptions-item label="命中率">
                  {{ formatRate(cacheStats.hitRate) }}
                </el-descriptions-item>
                <el-descriptions-item label="加载次数">
                  {{ cacheStats.loadCount || 0 }}
                </el-descriptions-item>
                <el-descriptions-item label="驱逐次数">
                  {{ cacheStats.evictionCount || 0 }}
                </el-descriptions-item>
                <el-descriptions-item label="平均加载时间(ms)">
                  {{ formatTime(cacheStats.averageLoadPenalty) }}
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 搜索和操作 -->
            <div class="search-section">
              <el-form :inline="true" :model="searchForm">
                <el-form-item label="关键字">
                  <el-input 
                    v-model="searchForm.keyword" 
                    placeholder="请输入缓存键关键字"
                    clearable
                    @keyup.enter="handleSearch"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
                  <el-button :icon="Refresh" @click="handleReset">重置</el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 缓存键列表 -->
            <el-table 
              v-loading="loading" 
              :data="cacheKeys" 
              border 
              style="width: 100%"
              @selection-change="handleSelectionChange"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="key" label="缓存键" min-width="200" show-overflow-tooltip />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button 
                    v-permission="'system:cache:query'"
                    type="primary" 
                    link 
                    size="small"
                    @click="handleViewValue(row)"
                  >
                    查看值
                  </el-button>
                  <el-button 
                    v-permission="'system:cache:delete'"
                    type="danger" 
                    link 
                    size="small"
                    @click="handleDeleteKey(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination">
              <el-button 
                v-permission="'system:cache:delete'"
                :disabled="selectedKeys.length === 0"
                type="danger"
                @click="handleBatchDelete"
              >
                批量删除
              </el-button>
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

          <el-empty v-else description="请选择一个缓存" :image-size="200" />
        </el-col>
      </el-row>
    </el-card>

    <!-- 缓存值查看对话框 -->
    <el-dialog
      v-model="valueDialogVisible"
      title="缓存值详情"
      width="800px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="缓存键">
          {{ currentValue.key }}
        </el-descriptions-item>
        <el-descriptions-item label="值类型">
          {{ currentValue.valueType }}
        </el-descriptions-item>
        <el-descriptions-item label="值">
          <pre style="max-height: 400px; overflow: auto; white-space: pre-wrap; word-wrap: break-word;">{{ formatValue(currentValue.value) }}</pre>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="valueDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  getAllCacheNames,
  getCacheStats,
  getCacheKeys,
  getCacheValue,
  removeCacheKey,
  removeCacheKeys,
  clearCache,
  clearAllCache
} from '@/api/cache'

const activeCacheName = ref('')
const cacheNames = ref([])
const loading = ref(false)
const cacheStats = ref(null)
const cacheKeys = ref([])
const selectedKeys = ref([])
const searchForm = reactive({
  keyword: ''
})
const pagination = reactive({
  pageNo: 1,
  pageSize: 20,
  total: 0
})

// 缓存值对话框
const valueDialogVisible = ref(false)
const currentValue = ref({})

// 格式化命中率
const formatRate = (rate) => {
  if (rate === undefined || rate === null) return '0%'
  return (rate * 100).toFixed(2) + '%'
}

// 格式化时间（纳秒转毫秒）
const formatTime = (nanos) => {
  if (nanos === undefined || nanos === null) return '0'
  return (nanos / 1000000).toFixed(2)
}

// 格式化值
const formatValue = (value) => {
  if (value === null || value === undefined) return 'null'
  if (typeof value === 'object') {
    try {
      return JSON.stringify(value, null, 2)
    } catch (e) {
      return String(value)
    }
  }
  return String(value)
}

// 获取缓存名称列表
const fetchCacheNames = async () => {
  try {
    const res = await getAllCacheNames()
    if (res.code === 200) {
      cacheNames.value = res.data || []
      if (cacheNames.value.length > 0 && !activeCacheName.value) {
        activeCacheName.value = cacheNames.value[0]
        fetchCacheData()
      }
    }
  } catch (error) {
    ElMessage.error('获取缓存列表失败')
  }
}

// 获取缓存数据（统计信息和键列表）
const fetchCacheData = async () => {
  if (!activeCacheName.value) return
  
  loading.value = true
  try {
    // 获取统计信息
    const statsRes = await getCacheStats(activeCacheName.value)
    if (statsRes.code === 200) {
      cacheStats.value = statsRes.data
    }
    
    // 获取键列表
    await fetchCacheKeys()
  } catch (error) {
    ElMessage.error('获取缓存数据失败')
  } finally {
    loading.value = false
  }
}

// 获取缓存键列表
const fetchCacheKeys = async () => {
  if (!activeCacheName.value) return
  
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword || undefined
    }
    const res = await getCacheKeys(activeCacheName.value, params)
    if (res.code === 200) {
      // 将键列表转换为对象数组，方便表格显示
      cacheKeys.value = (res.data.list || []).map(key => ({ key }))
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取缓存键列表失败')
  }
}

// 选择缓存
const handleCacheSelect = (cacheName) => {
  activeCacheName.value = cacheName
  pagination.pageNo = 1
  searchForm.keyword = ''
  fetchCacheData()
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchCacheKeys()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  pagination.pageNo = 1
  fetchCacheKeys()
}

// 查看值
const handleViewValue = async (row) => {
  try {
    const res = await getCacheValue(activeCacheName.value, row.key)
    if (res.code === 200) {
      currentValue.value = res.data
      valueDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取缓存值失败')
  }
}

// 删除键
const handleDeleteKey = (row) => {
  ElMessageBox.confirm('确定要删除该缓存键吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await removeCacheKey(activeCacheName.value, row.key)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchCacheData()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedKeys.value.length === 0) {
    ElMessage.warning('请选择要删除的缓存键')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedKeys.value.length} 个缓存键吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const keys = selectedKeys.value.map(row => row.key)
      const res = await removeCacheKeys(activeCacheName.value, keys)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        selectedKeys.value = []
        fetchCacheData()
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

// 清空缓存
const handleClearCache = () => {
  ElMessageBox.confirm(`确定要清空缓存 "${activeCacheName.value}" 吗？此操作不可恢复！`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await clearCache(activeCacheName.value)
      if (res.code === 200) {
        ElMessage.success('清空成功')
        fetchCacheData()
      }
    } catch (error) {
      ElMessage.error('清空失败')
    }
  })
}

// 清空所有缓存
const handleClearAll = () => {
  ElMessageBox.confirm('确定要清空所有缓存吗？此操作不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await clearAllCache()
      if (res.code === 200) {
        ElMessage.success('清空成功')
        fetchCacheNames()
        if (activeCacheName.value) {
          fetchCacheData()
        }
      }
    } catch (error) {
      ElMessage.error('清空失败')
    }
  })
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedKeys.value = selection
}

// 分页
const handleSizeChange = () => {
  fetchCacheKeys()
}

const handlePageChange = () => {
  fetchCacheKeys()
}

onMounted(() => {
  fetchCacheNames()
})
</script>

<style scoped>
.cache-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-section {
  margin-bottom: 20px;
}

.search-section {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

pre {
  margin: 0;
  font-family: 'Courier New', monospace;
  background-color: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
}
</style>

