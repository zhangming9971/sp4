<template>
  <div class="market-favorites-container">
    <Header :title="t('market.favorites')" />
    
    <PullRefresh v-model="refreshing" @refresh="onRefresh">
      <div v-if="loading && favoriteCoins.length === 0" class="favorites-loading">
        <van-loading type="spinner" vertical>{{ t('common.loading') }}</van-loading>
      </div>
      <div v-else-if="favoriteCoins.length === 0" class="favorites-empty">
        <van-empty :description="t('market.noFavorites')">
          <van-button type="primary" @click="goToMarket">{{ t('market.goToMarket') }}</van-button>
        </van-empty>
      </div>
      <div v-else>
        <van-cell-group inset>
          <van-cell :title="t('market.favorites')" :value="`${favoriteCoins.length} ${t('market.coins')}`" />
        </van-cell-group>
        <CoinCard
          v-for="coin in favoriteCoins"
          :key="coin.id || coin.symbol"
          :coin="coin"
          :is-favorite="true"
          @click="handleCoinClick"
          @toggle-favorite="handleToggleFavorite"
        />
      </div>
    </PullRefresh>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useMarketStore } from '@/stores/market'
import Header from '@/components/Header.vue'
import PullRefresh from '@/components/PullRefresh.vue'
import CoinCard from '@/components/Market/CoinCard.vue'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()
const marketStore = useMarketStore()

const loading = ref(false)
const refreshing = ref(false)

// 自选币种列表
const favoriteCoins = computed(() => marketStore.favoriteCoins)

// 刷新数据
const onRefresh = async () => {
  refreshing.value = true
  try {
    await marketStore.fetchFavoriteCoins(true)
  } catch (error) {
    logger.error('刷新自选列表失败:', error)
    toast.fail('刷新失败')
  } finally {
    refreshing.value = false
  }
}

// 处理币种点击
const handleCoinClick = (coin) => {
  router.push(`/market/detail/${coin.symbol}`)
}

// 处理收藏切换
const handleToggleFavorite = async (coin) => {
  try {
    await marketStore.removeFavorite(coin.symbol)
    toast.success(t('market.removeFavoriteSuccess'))
  } catch (error) {
    logger.error('移除自选失败:', error)
    toast.fail(error.message || '操作失败')
  }
}

// 跳转到市场
const goToMarket = () => {
  router.push('/market')
}

onMounted(async () => {
  loading.value = true
  try {
    await marketStore.fetchFavoriteCoins()
  } catch (error) {
    logger.error('加载自选列表失败:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.market-favorites-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.favorites-loading,
.favorites-empty {
  padding: 40px 20px;
  text-align: center;
}
</style>

