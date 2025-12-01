<template>
  <van-popup
    v-if="safeNoticeData"
    :show="show"
    position="center"
    :style="{ width: '85%', borderRadius: '12px' }"
    :close-on-click-overlay="!safeNoticeData.closeOnOverlay"
    @update:show="handleUpdateShow"
    @close="handleClose"
  >
    <div class="notice-popup">
      <div v-if="safeNoticeData.showClose" class="notice-close" @click="handleClose">
        <van-icon name="cross" />
      </div>
      <div v-if="safeNoticeData.image" class="notice-image">
        <img v-lazy="safeNoticeData.image" :alt="safeNoticeData.title || ''" />
      </div>
      <div class="notice-content">
        <div v-if="safeNoticeData.title" class="notice-title">{{ safeNoticeData.title }}</div>
        <div v-if="safeNoticeData.content" class="notice-text" v-html="safeNoticeData.content"></div>
        <div v-if="safeNoticeData.showButton" class="notice-actions">
          <van-button
            v-if="safeNoticeData.buttonText"
            block
            type="primary"
            @click="handleConfirm"
          >
            {{ safeNoticeData.buttonText }}
          </van-button>
        </div>
      </div>
    </div>
  </van-popup>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  show: {
    type: Boolean,
    default: false
  },
  noticeData: {
    type: Object,
    default: () => ({
      id: null,
      title: '',
      content: '',
      image: '',
      buttonText: '我知道了',
      showClose: true,
      showButton: true,
      closeOnOverlay: false,
      linkUrl: '',
      linkType: 'page',
      openType: '_self'
    })
  }
})

const router = useRouter()
const emit = defineEmits(['update:show', 'confirm', 'close'])

// 安全的noticeData，确保不为null
const safeNoticeData = computed(() => {
  if (!props.noticeData) {
    return {
      id: null,
      title: '',
      content: '',
      image: '',
      buttonText: '我知道了',
      showClose: true,
      showButton: true,
      closeOnOverlay: false,
      linkUrl: '',
      linkType: 'page',
      openType: '_self'
    }
  }
  return props.noticeData
})

const handleUpdateShow = (value) => {
  emit('update:show', value)
}

const handleClose = () => {
  emit('update:show', false)
  emit('close')
}

const handleConfirm = () => {
  if (safeNoticeData.value?.linkUrl) {
    if (safeNoticeData.value.linkType === 'page') {
      router.push(safeNoticeData.value.linkUrl)
    } else {
      window.open(safeNoticeData.value.linkUrl, safeNoticeData.value.openType || '_self')
    }
  }
  emit('confirm')
  handleClose()
}
</script>

<style scoped>
.notice-popup {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
}

.notice-close {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 50%;
  color: #fff;
  z-index: 10;
  cursor: pointer;
}

.notice-image {
  width: 100%;
  max-height: 200px;
  overflow: hidden;
}

.notice-image img {
  width: 100%;
  height: auto;
  display: block;
}

.notice-content {
  padding: 20px;
}

.notice-title {
  font-size: 18px;
  font-weight: bold;
  color: #323233;
  margin-bottom: 12px;
  text-align: center;
}

.notice-text {
  font-size: 14px;
  color: #646566;
  line-height: 1.6;
  margin-bottom: 20px;
  max-height: 300px;
  overflow-y: auto;
}

.notice-actions {
  margin-top: 20px;
}
</style>
