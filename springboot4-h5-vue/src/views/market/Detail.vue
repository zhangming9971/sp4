<template>
  <div class="market-detail-container">
    <Header :title="coinDetail?.name || symbol" />
    
    <div v-if="loading" class="detail-loading">
      <van-loading type="spinner" vertical>{{ t('common.loading') }}</van-loading>
    </div>

    <div v-else-if="coinDetail" class="detail-content">
      <!-- 币种头部信息 -->
      <div class="detail-header">
        <div class="coin-header-info">
          <div class="coin-icon-large">
            <img v-if="coinDetail.image" v-lazy="coinDetail.image" :alt="coinDetail.name" />
            <div v-else class="coin-icon-placeholder">{{ symbol?.charAt(0) || '?' }}</div>
          </div>
          <div class="coin-header-text">
            <div class="coin-name-large">{{ coinDetail.name }}</div>
            <div class="coin-symbol-large">{{ coinDetail.symbol }}</div>
          </div>
        </div>
        <div class="coin-price-header">
          <div class="price-large">{{ formattedPrice }}</div>
          <PriceChange :change="priceChange" :show-icon="true" />
        </div>
        <div class="coin-actions">
          <van-button
            :type="isFavorite ? 'default' : 'primary'"
            size="small"
            @click="handleToggleFavorite"
          >
            <van-icon :name="isFavorite ? 'star' : 'star-o'" />
            {{ isFavorite ? t('market.removeFavorite') : t('market.addFavorite') }}
          </van-button>
        </div>
      </div>

      <!-- K线图 -->
      <div class="detail-chart">
        <PriceChart
          :symbol="symbol"
          :current-price="currentPrice"
          :price-change="priceChange"
          :default-interval="selectedInterval"
          @interval-change="handleIntervalChange"
        />
      </div>

      <!-- 数据卡片 -->
      <div class="detail-stats">
        <van-cell-group inset>
          <van-cell :title="t('market.marketCap')" :value="formattedMarketCap" />
          <van-cell :title="t('market.volume24h')" :value="formattedVolume24h" />
          <van-cell :title="t('market.circulatingSupply')" :value="formattedCirculatingSupply" />
          <van-cell :title="t('market.totalSupply')" :value="formattedTotalSupply" />
          <van-cell :title="t('market.maxSupply')" :value="formattedMaxSupply" />
          <van-cell :title="t('market.change24h')">
            <template #value>
              <PriceChange :change="priceChange" :show-icon="true" />
            </template>
          </van-cell>
          <van-cell :title="t('market.high24h')" :value="formattedHigh24h" />
          <van-cell :title="t('market.low24h')" :value="formattedLow24h" />
        </van-cell-group>
      </div>
    </div>

    <div v-else class="detail-error">
      <van-empty :description="t('common.loadFailed')" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useMarketStore } from '@/stores/market'
import Header from '@/components/Header.vue'
import PriceChart from '@/components/Market/PriceChart.vue'
import PriceChange from '@/components/Market/PriceChange.vue'
import { formatPrice, formatMarketCap, formatVolume, formatSupply } from '@/utils/price'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

const route = useRoute()
const { t } = useI18n()
const marketStore = useMarketStore()

const loading = ref(false)
const coinDetail = ref(null)
const selectedInterval = ref('1d')

// 币种符号
const symbol = computed(() => route.params.symbol?.toUpperCase())

// 当前价格
const currentPrice = computed(() => {
  const realTimePrice = marketStore.getCoinPrice(symbol.value)
  if (realTimePrice && realTimePrice.price) {
    return realTimePrice.price
  }
  return coinDetail.value?.currentPrice || coinDetail.value?.price || 0
})

// 价格变化
const priceChange = computed(() => {
  const realTimePrice = marketStore.getCoinPrice(symbol.value)
  if (realTimePrice && realTimePrice.priceChange24h !== undefined) {
    return realTimePrice.priceChange24h
  }
  return coinDetail.value?.priceChange24h || 0
})

// 是否已收藏
const isFavorite = computed(() => {
  return marketStore.isFavorite(symbol.value)
})

// 格式化价格
const formattedPrice = computed(() => {
  return formatPrice(currentPrice.value, 2, '$')
})

// 格式化市值
const formattedMarketCap = computed(() => {
  return formatMarketCap(coinDetail.value?.marketCap)
})

// 格式化24h交易量
const formattedVolume24h = computed(() => {
  return formatVolume(coinDetail.value?.totalVolume24h)
})

// 格式化流通量
const formattedCirculatingSupply = computed(() => {
  return formatSupply(coinDetail.value?.circulatingSupply, symbol.value)
})

// 格式化总量
const formattedTotalSupply = computed(() => {
  return formatSupply(coinDetail.value?.totalSupply, symbol.value)
})

// 格式化最大供应量
const formattedMaxSupply = computed(() => {
  return formatSupply(coinDetail.value?.maxSupply, symbol.value)
})

// 格式化24h最高价
const formattedHigh24h = computed(() => {
  return formatPrice(coinDetail.value?.high24h, 2, '$')
})

// 格式化24h最低价
const formattedLow24h = computed(() => {
  return formatPrice(coinDetail.value?.low24h, 2, '$')
})

// 加载币种详情
const loadCoinDetail = async () => {
  if (!symbol.value) {
    toast.fail(t('market.invalidSymbol'))
    return
  }

  loading.value = true
  try {
    const detail = await marketStore.fetchCoinDetail(symbol.value, true)
    coinDetail.value = detail

    // 订阅实时价格
    marketStore.subscribePrices([symbol.value])
  } catch (error) {
    logger.error('加载币种详情失败:', error)
    toast.fail(error.message || t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 处理时间周期变化
const handleIntervalChange = (interval) => {
  selectedInterval.value = interval
}

// 处理收藏切换
const handleToggleFavorite = async () => {
  try {
    if (isFavorite.value) {
      await marketStore.removeFavorite(symbol.value)
      toast.success(t('market.removeFavoriteSuccess'))
    } else {
      await marketStore.addFavorite(symbol.value)
      toast.success(t('market.addFavoriteSuccess'))
    }
  } catch (error) {
    logger.error('切换收藏失败:', error)
    toast.fail(error.message || '操作失败')
  }
}

onMounted(() => {
  loadCoinDetail()
})

onUnmounted(() => {
  // 取消订阅价格
  marketStore.unsubscribePrices([symbol.value])
})
</script>

<style scoped>
.market-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.detail-loading {
  padding: 40px 20px;
  text-align: center;
}

.detail-content {
  padding-bottom: 20px;
}

.detail-header {
  background: #fff;
  padding: 20px 16px;
  margin-bottom: 10px;
}

.coin-header-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.coin-icon-large {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.coin-icon-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.coin-icon-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.coin-header-text {
  flex: 1;
}

.coin-name-large {
  font-size: 20px;
  font-weight: 600;
  color: #323233;
  margin-bottom: 4px;
}

.coin-symbol-large {
  font-size: 14px;
  color: #969799;
}

.coin-price-header {
  margin-bottom: 16px;
}

.price-large {
  font-size: 32px;
  font-weight: 700;
  color: #323233;
  margin-bottom: 8px;
}

.coin-actions {
  display: flex;
  gap: 12px;
}

.detail-chart {
  margin-bottom: 10px;
}

.detail-stats {
  margin-bottom: 10px;
}

.detail-error {
  padding: 40px 20px;
  text-align: center;
}
</style>

