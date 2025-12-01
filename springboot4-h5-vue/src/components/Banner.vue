<template>
  <div v-if="showBanner && bannerList.length > 0" class="banner-container">
    <van-swipe
      :autoplay="autoplay"
      :duration="duration"
      :interval="interval"
      :indicator-color="indicatorColor"
      :show-indicators="showIndicators"
      :loop="loop"
      class="banner-swipe"
    >
      <van-swipe-item
        v-for="(item, index) in bannerList"
        :key="item.id || index"
        class="banner-item"
        @click="handleBannerClick(item)"
      >
        <img
          v-lazy="item.imageUrl"
          :alt="item.title || 'Banner'"
          class="banner-image"
          @error="handleImageError"
        />
        <div v-if="item.title" class="banner-title">{{ item.title }}</div>
      </van-swipe-item>
    </van-swipe>
  </div>
</template>

<script setup>
import { computed } from 'vue'
// Vant组件已在main.js中全局注册
import { useRouter } from 'vue-router'
import { useConfigStore } from '@/stores/config'
import logger from '@/utils/logger'

const props = defineProps({
  // 是否显示Banner（如果配置中有，优先使用配置）
  show: {
    type: Boolean,
    default: undefined
  },
  // Banner列表（如果提供，优先使用）
  list: {
    type: Array,
    default: () => []
  },
  // 自动播放
  autoplay: {
    type: Boolean,
    default: true
  },
  // 动画时长（ms）
  duration: {
    type: Number,
    default: 500
  },
  // 自动播放间隔（ms）
  interval: {
    type: Number,
    default: 3000
  },
  // 指示器颜色
  indicatorColor: {
    type: String,
    default: '#1989fa'
  },
  // 是否显示指示器
  showIndicators: {
    type: Boolean,
    default: true
  },
  // 是否循环播放
  loop: {
    type: Boolean,
    default: true
  }
})

const router = useRouter()
const configStore = useConfigStore()

// 从配置获取Banner信息
const bannerConfig = computed(() => configStore.bannerConfig)

// 是否显示Banner
const showBanner = computed(() => {
  if (props.show !== undefined) return props.show
  return bannerConfig.value?.showBanner !== 0
})

// Banner列表
const bannerList = computed(() => {
  if (props.list && props.list.length > 0) return props.list
  return bannerConfig.value?.bannerList || []
})

// 处理Banner点击
const handleBannerClick = (item) => {
  if (!item.linkUrl || !item.linkType) return

  if (item.linkType === 'page') {
    // 页面跳转
    router.push(item.linkUrl)
  } else if (item.linkType === 'url') {
    // 外部链接
    window.open(item.linkUrl, item.openType || '_self')
  } else if (item.linkType === 'action') {
    // 自定义动作（可以通过事件通知父组件）
    // 这里可以根据需要扩展
    logger.debug('Banner自定义动作:', item.action)
  }
}

// 图片加载错误处理
const handleImageError = (e) => {
  logger.error('Banner图片加载失败:', e)
  e.target.style.display = 'none'
}
</script>

<style scoped>
.banner-container {
  width: 100%;
  margin-bottom: 10px;
}

.banner-swipe {
  width: 100%;
  height: 200px;
}

.banner-item {
  position: relative;
  width: 100%;
  height: 100%;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-title {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 10px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.6), transparent);
  color: #fff;
  font-size: 14px;
}
</style>

