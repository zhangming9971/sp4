<template>
  <van-popup
    v-model:show="show"
    position="bottom"
    :style="{ padding: '20px' }"
    @close="handleClose"
  >
    <div class="share-popup">
      <div class="share-title">分享到</div>
      <div class="share-options">
        <div
          v-for="option in shareOptions"
          :key="option.platform"
          class="share-option"
          @click="handleShare(option.platform)"
        >
          <div class="share-icon">
            <van-icon :name="option.icon" size="40" :color="option.color" />
          </div>
          <div class="share-label">{{ option.label }}</div>
        </div>
      </div>
      <div class="share-cancel" @click="handleClose">
        <van-button block>取消</van-button>
      </div>
    </div>
  </van-popup>
</template>

<script setup>
import { ref, computed } from 'vue'
import { share } from '@/utils/share'

const props = defineProps({
  // 是否显示
  show: {
    type: Boolean,
    default: false
  },
  // 分享数据
  shareData: {
    type: Object,
    default: () => ({
      title: document.title,
      desc: '',
      link: window.location.href,
      imgUrl: ''
    })
  },
  // 支持的分享平台
  platforms: {
    type: Array,
    default: () => ['wechat', 'qq', 'weibo', 'copy']
  }
})

const emit = defineEmits(['update:show', 'share'])

// 分享选项配置
const shareOptionsConfig = {
  wechat: {
    label: '微信',
    icon: 'wechat',
    color: '#07c160'
  },
  qq: {
    label: 'QQ',
    icon: 'qq',
    color: '#12b7f5'
  },
  weibo: {
    label: '微博',
    icon: 'weibo',
    color: '#e6162d'
  },
  copy: {
    label: '复制链接',
    icon: 'link',
    color: '#1989fa'
  }
}

// 过滤后的分享选项
const shareOptions = computed(() => {
  return props.platforms
    .filter(platform => shareOptionsConfig[platform])
    .map(platform => ({
      platform,
      ...shareOptionsConfig[platform]
    }))
})

// 处理分享
const handleShare = (platform) => {
  share(platform, props.shareData)
  emit('share', platform)
  handleClose()
}

// 关闭弹窗
const handleClose = () => {
  emit('update:show', false)
}
</script>

<style scoped>
.share-popup {
  background: #fff;
  border-radius: 16px 16px 0 0;
}

.share-title {
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.share-options {
  display: flex;
  justify-content: space-around;
  padding: 30px 20px;
}

.share-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.share-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
}

.share-label {
  font-size: 14px;
  color: #333;
}

.share-cancel {
  padding: 10px 20px 20px;
}
</style>

