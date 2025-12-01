<template>
  <div class="skeleton-container">
    <div v-if="type === 'text'" class="skeleton-text" :style="textStyle"></div>
    <div v-else-if="type === 'avatar'" class="skeleton-avatar" :style="avatarStyle"></div>
    <div v-else-if="type === 'image'" class="skeleton-image" :style="imageStyle"></div>
    <div v-else-if="type === 'button'" class="skeleton-button" :style="buttonStyle"></div>
    <div v-else class="skeleton-default" :style="defaultStyle"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 骨架屏类型：text, avatar, image, button, default
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['text', 'avatar', 'image', 'button', 'default'].includes(value)
  },
  // 宽度
  width: {
    type: [String, Number],
    default: '100%'
  },
  // 高度
  height: {
    type: [String, Number],
    default: '20px'
  },
  // 是否圆形（用于avatar）
  round: {
    type: Boolean,
    default: false
  }
})

const textStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height
}))

const avatarStyle = computed(() => {
  const size = typeof props.width === 'number' ? props.width : parseInt(props.width) || 40
  return {
    width: `${size}px`,
    height: `${size}px`,
    borderRadius: props.round ? '50%' : '4px'
  }
})

const imageStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height
}))

const buttonStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height
}))

const defaultStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height
}))
</script>

<style scoped>
.skeleton-container {
  display: inline-block;
}

.skeleton-text,
.skeleton-avatar,
.skeleton-image,
.skeleton-button,
.skeleton-default {
  background: linear-gradient(
    90deg,
    #f0f0f0 25%,
    #e0e0e0 50%,
    #f0f0f0 75%
  );
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
}

.skeleton-avatar {
  border-radius: 50%;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>

