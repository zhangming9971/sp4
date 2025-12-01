<template>
  <div class="market-list">
    <div v-if="loading && coins.length === 0" class="market-loading">
      <van-loading type="spinner" vertical>{{ t('common.loading') }}</van-loading>
    </div>
    <div v-else-if="coins.length === 0" class="market-empty">
      <van-empty :description="t('common.noData')" />
    </div>
    <div v-else>
      <CoinCard
        v-for="coin in coins"
        :key="coin.id || coin.symbol"
        :coin="coin"
        :is-favorite="favorites.includes(coin.symbol)"
        @click="handleCoinClick"
        @toggle-favorite="handleToggleFavorite"
      />
      <div v-if="showLoadMore" class="market-load-more" @click="handleLoadMore">
        <van-loading v-if="loading" type="spinner" />
        <span v-else>{{ t('common.loadMore') }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import CoinCard from './CoinCard.vue'

const props = defineProps({
  // 币种列表
  coins: {
    type: Array,
    default: () => []
  },
  // 加载状态
  loading: {
    type: Boolean,
    default: false
  },
  // 自选币种符号列表
  favorites: {
    type: Array,
    default: () => []
  },
  // 是否显示加载更多
  showLoadMore: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['coin-click', 'toggle-favorite', 'load-more'])

const { t } = useI18n()

// 处理币种点击
const handleCoinClick = (coin) => {
  emit('coin-click', coin)
}

// 处理收藏切换
const handleToggleFavorite = (coin) => {
  emit('toggle-favorite', coin)
}

// 处理加载更多
const handleLoadMore = () => {
  if (!props.loading) {
    emit('load-more')
  }
}
</script>

<style scoped>
.market-list {
  padding-bottom: 20px;
}

.market-loading,
.market-empty {
  padding: 40px 20px;
  text-align: center;
}

.market-load-more {
  text-align: center;
  padding: 16px;
  color: #1989fa;
  cursor: pointer;
}
</style>

