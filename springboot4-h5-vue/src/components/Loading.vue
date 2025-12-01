<template>
  <!-- 全屏加载遮罩 -->
  <van-overlay v-if="fullscreen && loading" :show="loading" class="loading-overlay">
    <div class="loading-wrapper">
      <van-loading :type="type" :size="size" :color="color" :text="text" />
    </div>
  </van-overlay>
  
  <!-- 普通加载 -->
  <div v-else-if="loading" class="loading-container" :class="{ 'loading-inline': inline }">
    <van-loading :type="type" :size="size" :color="color" :text="text" />
  </div>
</template>

<script setup>
// Vant组件已在main.js中全局注册

defineProps({
  loading: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    default: 'spinner' // spinner, circular
  },
  size: {
    type: String,
    default: '24px'
  },
  color: {
    type: String,
    default: '#1989fa'
  },
  text: {
    type: String,
    default: ''
  },
  // 是否全屏显示
  fullscreen: {
    type: Boolean,
    default: false
  },
  // 是否内联显示（不占满容器）
  inline: {
    type: Boolean,
    default: false
  }
})
</script>

<style scoped>
.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  min-height: 100px;
}

.loading-container.loading-inline {
  display: inline-flex;
  padding: 10px;
  min-height: auto;
}

.loading-overlay {
  z-index: 9999;
}

.loading-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
</style>

