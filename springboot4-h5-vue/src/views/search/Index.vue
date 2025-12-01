<template>
  <div class="search-container">
    <van-nav-bar :title="t('search.title')" fixed placeholder />
    
    <div class="search-header">
      <van-search
        v-model="keyword"
        :placeholder="t('search.placeholder')"
        show-action
        @search="handleSearch"
        @cancel="handleCancel"
      />
    </div>

    <div v-if="!hasSearched" class="search-content">
      <!-- 搜索历史 -->
      <div v-if="searchHistory.length > 0" class="search-section">
        <div class="section-header">
          <span>{{ t('search.history') }}</span>
          <van-icon name="delete-o" @click="clearHistory" />
        </div>
        <div class="history-tags">
          <van-tag
            v-for="(item, index) in searchHistory"
            :key="index"
            type="primary"
            plain
            @click="searchByHistory(item)"
          >
            {{ item }}
          </van-tag>
        </div>
      </div>

      <!-- 热门搜索 -->
      <div v-if="hotSearches.length > 0" class="search-section">
        <div class="section-header">
          <span>{{ t('search.hot') }}</span>
        </div>
        <div class="hot-tags">
          <van-tag
            v-for="(item, index) in hotSearches"
            :key="index"
            type="danger"
            plain
            @click="searchByHot(item)"
          >
            {{ item }}
          </van-tag>
        </div>
      </div>
    </div>

    <!-- 搜索结果 -->
    <div v-else class="search-results">
      <van-loading v-if="loading" type="spinner" vertical>{{ t('common.loading') }}</van-loading>
      <Empty v-else-if="searchResults.length === 0" :description="t('search.noResult')" />
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        :finished-text="t('common.noMore')"
        @load="loadMore"
      >
        <van-cell
          v-for="item in searchResults"
          :key="item.id"
          :title="item.title"
          :label="item.description"
          is-link
          @click="handleItemClick(item)"
        />
      </van-list>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import dialog from '@/utils/dialog'
import { search, getHotSearches, getSearchHistory, clearSearchHistory } from '@/api/search'
import { localStorage } from '@/utils/storage'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const keyword = ref('')
const hasSearched = ref(false)
const loading = ref(false)
const finished = ref(false)
const searchResults = ref([])
const searchHistory = ref([])
const hotSearches = ref([])
const page = ref(1)
const pageSize = ref(20)

// 搜索
const handleSearch = async (value) => {
  if (!value.trim()) {
    toast.text(t('search.placeholder'))
    return
  }

  keyword.value = value.trim()
  hasSearched.value = true
  page.value = 1
  searchResults.value = []
  finished.value = false

  // 保存搜索历史
  saveSearchHistory(keyword.value)

  await loadSearchResults()
}

// 加载搜索结果
const loadSearchResults = async () => {
  loading.value = true

  try {
    const res = await search({
      keyword: keyword.value,
      page: page.value,
      size: pageSize.value
    })

    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data || []
      if (page.value === 1) {
        searchResults.value = list
      } else {
        searchResults.value.push(...list)
      }

      if (list.length < pageSize.value) {
        finished.value = true
      }
    }
  } catch (error) {
    logger.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = async () => {
  if (finished.value) return
  page.value++
  await loadSearchResults()
}

// 取消搜索
const handleCancel = () => {
  router.back()
}

// 通过历史记录搜索
const searchByHistory = (item) => {
  keyword.value = item
  handleSearch(item)
}

// 通过热门搜索
const searchByHot = (item) => {
  keyword.value = item
  handleSearch(item)
}

// 保存搜索历史
const saveSearchHistory = (keyword) => {
  const history = localStorage.get('searchHistory', [])
  if (!history.includes(keyword)) {
    history.unshift(keyword)
    // 最多保存10条
    if (history.length > 10) {
      history.pop()
    }
    localStorage.set('searchHistory', history)
    searchHistory.value = history
  }
}

// 清除搜索历史
const clearHistory = async () => {
  try {
    await dialog.confirm({
      title: t('common.confirm'),
      message: t('search.clearHistoryConfirm')
    })
    
    await clearSearchHistory()
    localStorage.remove('searchHistory')
    searchHistory.value = []
    toast.success(t('search.historyCleared'))
  } catch {
    // 用户取消
  }
}

// 点击搜索结果项
const handleItemClick = (item) => {
  // 根据item类型跳转到对应页面
  logger.debug('点击搜索结果:', item)
}

// 初始化
onMounted(async () => {
  // 加载搜索历史
  const history = localStorage.get('searchHistory', [])
  searchHistory.value = history

  // 加载热门搜索
  try {
    const res = await getHotSearches()
    if (res && res.code === 200 && res.data) {
      hotSearches.value = res.data.list || res.data || []
    }
  } catch (error) {
    logger.error('获取热门搜索失败:', error)
  }
})
</script>

<style scoped>
.search-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.search-header {
  background: #fff;
  padding: 10px;
}

.search-content {
  padding: 20px;
}

.search-section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  font-size: 16px;
  font-weight: 600;
}

.history-tags,
.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.search-results {
  padding: 10px;
}
</style>

