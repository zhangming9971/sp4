<template>
  <div class="market-container">
    <Header :title="t('market.title')" />
    
    <PullRefresh v-model="refreshing" @refresh="onRefresh">
      <!-- 市场概览 -->
      <div v-if="marketStore.marketOverview" class="market-overview-section">
        <MarketOverview :market-data="marketStore.marketOverview" />
      </div>

      <!-- 搜索栏 -->
      <div class="market-search">
        <Search
          v-model="searchKeyword"
          :placeholder="t('market.searchPlaceholder')"
          show-action
          @search="handleSearch"
          @cancel="handleCancelSearch"
        />
      </div>

      <!-- 标签页：全部/自选/热门 -->
      <van-tabs v-model:active="activeTab" @change="handleTabChange">
        <van-tab :title="t('market.all')" name="all">
          <MarketList
            :coins="marketStore.marketList"
            :loading="marketStore.loading"
            :favorites="favoriteSymbols"
            :show-load-more="hasMore && activeTab === 'all'"
            @coin-click="handleCoinClick"
            @toggle-favorite="handleToggleFavorite"
            @load-more="handleLoadMore"
          />
        </van-tab>
        <van-tab :title="t('market.favorites')" name="favorites">
          <MarketList
            :coins="marketStore.favoriteCoins"
            :loading="favoritesLoading"
            :favorites="favoriteSymbols"
            @coin-click="handleCoinClick"
            @toggle-favorite="handleToggleFavorite"
          />
        </van-tab>
        <van-tab :title="t('market.trending')" name="trending">
          <TrendingCoins
            :coins="marketStore.trendingCoins"
            :title="t('market.trending')"
            @coin-click="handleCoinClick"
            @more-click="handleTrendingMore"
          />
        </van-tab>
      </van-tabs>

      <!-- 排序选择器 -->
      <van-popup v-model:show="showSortPicker" position="bottom">
        <van-picker
          :columns="sortColumns"
          @confirm="handleSortConfirm"
          @cancel="showSortPicker = false"
        />
      </van-popup>
    </PullRefresh>

    <!-- 底部TabBar -->
    <TabBar />

    <!-- 排序按钮（固定在底部） -->
    <div class="market-sort-button" @click="showSortPicker = true">
      <van-icon name="sort" />
      <span>{{ currentSortLabel }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useMarketStore } from '@/stores/market'
import Header from '@/components/Header.vue'
import Search from '@/components/Search.vue'
import PullRefresh from '@/components/PullRefresh.vue'
import TabBar from '@/components/TabBar.vue'
import MarketOverview from '@/components/Market/MarketOverview.vue'
import TrendingCoins from '@/components/Market/TrendingCoins.vue'
import MarketList from '@/components/Market/MarketList.vue'
import toast from '@/utils/toast'
import logger from '@/utils/logger'
import { API_CONFIG } from '@/config'

const router = useRouter()
const { t } = useI18n()
const marketStore = useMarketStore()

const refreshing = ref(false)
const activeTab = ref('all')
const searchKeyword = ref('')
const showSortPicker = ref(false)
const favoritesLoading = ref(false)

// 排序选项
const sortColumns = [
  { text: t('market.sort.marketCapDesc'), value: 'market_cap_desc' },
  { text: t('market.sort.marketCapAsc'), value: 'market_cap_asc' },
  { text: t('market.sort.priceDesc'), value: 'price_desc' },
  { text: t('market.sort.priceAsc'), value: 'price_asc' },
  { text: t('market.sort.volumeDesc'), value: 'volume_desc' },
  { text: t('market.sort.change24hDesc'), value: 'change_24h_desc' },
  { text: t('market.sort.change24hAsc'), value: 'change_24h_asc' }
]

// 当前排序标签
const currentSortLabel = computed(() => {
  const sort = marketStore.currentSort
  const option = sortColumns.find(col => col.value === sort)
  return option ? option.text : t('market.sort.marketCapDesc')
})

// 自选币种符号列表
const favoriteSymbols = computed(() => {
  return marketStore.favoriteCoins.map(coin => coin.symbol)
})

// 是否有更多数据
const hasMore = computed(() => {
  const pagination = marketStore.pagination
  if (!pagination) return false
  const current = pagination.page || 1
  const size = pagination.size || 50
  const total = pagination.total || 0
  return current * size < total
})

// 刷新数据
const onRefresh = async () => {
  refreshing.value = true
  try {
    await Promise.all([
      marketStore.fetchMarketOverview(true),
      marketStore.fetchMarketList({}, true),
      marketStore.fetchTrendingCoins(10, true),
      loadTabData()
    ])
  } catch (error) {
    logger.error('刷新数据失败:', error)
    toast.fail('刷新失败')
  } finally {
    refreshing.value = false
  }
}

// 加载标签页数据
const loadTabData = async () => {
  switch (activeTab.value) {
    case 'all':
      await marketStore.fetchMarketList({
        search: searchKeyword.value
      })
      break
    case 'favorites':
      favoritesLoading.value = true
      try {
        await marketStore.fetchFavoriteCoins(true)
      } finally {
        favoritesLoading.value = false
      }
      break
    case 'trending':
      await marketStore.fetchTrendingCoins(10, true)
      break
  }
}

// 处理标签页切换
const handleTabChange = (name) => {
  loadTabData()
}

// 处理搜索
const handleSearch = (value) => {
  searchKeyword.value = value
  marketStore.fetchMarketList({
    search: value
  })
}

// 处理取消搜索
const handleCancelSearch = () => {
  searchKeyword.value = ''
  marketStore.fetchMarketList({
    search: ''
  })
}

// 处理排序确认
const handleSortConfirm = ({ selectedOptions }) => {
  const sort = selectedOptions[0].value
  marketStore.fetchMarketList({
    sort
  })
  showSortPicker.value = false
}

// 处理币种点击
const handleCoinClick = (coin) => {
  router.push(`/market/detail/${coin.symbol}`)
}

// 处理收藏切换
const handleToggleFavorite = async (coin) => {
  const isFavorite = marketStore.isFavorite(coin.symbol)
  try {
    if (isFavorite) {
      await marketStore.removeFavorite(coin.symbol)
      toast.success(t('market.removeFavoriteSuccess'))
    } else {
      await marketStore.addFavorite(coin.symbol)
      toast.success(t('market.addFavoriteSuccess'))
    }
  } catch (error) {
    logger.error('切换收藏失败:', error)
    toast.fail(error.message || '操作失败')
  }
}

// 处理加载更多
const handleLoadMore = async () => {
  if (marketStore.loading || !hasMore.value) {
    return
  }
  const nextPage = (marketStore.pagination?.page || 1) + 1
  try {
    await marketStore.fetchMarketList({
      page: nextPage,
      size: marketStore.pagination?.size || 50,
      sort: marketStore.currentSort,
      search: marketStore.currentSearch || searchKeyword.value
    }, false)
  } catch (error) {
    logger.error('加载更多失败:', error)
    toast.fail(t('common.loadMoreFailed'))
  }
}

// 处理热门更多
const handleTrendingMore = () => {
  activeTab.value = 'all'
  marketStore.fetchMarketList({
    sort: 'change_24h_desc'
  })
}

// 初始化
onMounted(async () => {
  // 加载数据
  await Promise.all([
    marketStore.fetchMarketOverview(),
    marketStore.fetchMarketList(),
    marketStore.fetchTrendingCoins(),
    marketStore.fetchFavoriteCoins()
  ])

  // 连接WebSocket（如果已登录）
  const { useAuthStore } = await import('@/stores/auth')
  const authStore = useAuthStore()
  if (authStore.isLoggedIn) {
    const baseURL = API_CONFIG.getBaseURL()
    const wsUrl = `${baseURL.replace(/^https?:/, 'ws:')}/api/h5/market/ws`
    marketStore.connectWebSocket(wsUrl)
  }
})

onUnmounted(() => {
  // 断开WebSocket
  marketStore.disconnectWebSocket()
})
</script>

<style scoped>
.market-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px;
}

.market-overview-section {
  margin-bottom: 10px;
}

.market-search {
  background: #fff;
  padding: 10px 16px;
  margin-bottom: 10px;
}

.market-sort-button {
  position: fixed;
  bottom: 80px;
  right: 16px;
  background: #1989fa;
  color: #fff;
  padding: 8px 16px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 99;
  cursor: pointer;
}
</style>

