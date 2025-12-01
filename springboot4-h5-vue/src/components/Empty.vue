<template>
  <div class="empty-container">
    <div class="empty-content">
      <div v-if="image" class="empty-image">
        <img :src="image" :alt="description" />
      </div>
      <div v-else-if="icon" class="empty-icon">
        <van-icon :name="icon" :size="iconSize" :color="iconColor" />
      </div>
      <div v-else class="empty-icon default-icon">
        <van-icon name="inbox" size="80" color="#c8c9cc" />
      </div>
      
      <div v-if="title" class="empty-title">{{ title }}</div>
      <div v-if="description" class="empty-description">{{ description }}</div>
      
      <div v-if="showAction && actionText" class="empty-action">
        <van-button
          :type="actionType"
          :size="actionSize"
          @click="handleAction"
        >
          {{ actionText }}
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  // 图片URL
  image: {
    type: String,
    default: ''
  },
  // 图标名称
  icon: {
    type: String,
    default: ''
  },
  // 图标大小
  iconSize: {
    type: [String, Number],
    default: 80
  },
  // 图标颜色
  iconColor: {
    type: String,
    default: '#c8c9cc'
  },
  // 标题
  title: {
    type: String,
    default: '暂无数据'
  },
  // 描述
  description: {
    type: String,
    default: ''
  },
  // 是否显示操作按钮
  showAction: {
    type: Boolean,
    default: false
  },
  // 操作按钮文字
  actionText: {
    type: String,
    default: '刷新'
  },
  // 操作按钮类型
  actionType: {
    type: String,
    default: 'primary'
  },
  // 操作按钮大小
  actionSize: {
    type: String,
    default: 'normal'
  }
})

const emit = defineEmits(['action'])

const handleAction = () => {
  emit('action')
}
</script>

<style scoped>
.empty-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  padding: 40px 20px;
}

.empty-content {
  text-align: center;
}

.empty-image {
  margin-bottom: 16px;
}

.empty-image img {
  max-width: 200px;
  max-height: 200px;
}

.empty-icon {
  margin-bottom: 16px;
}

.default-icon {
  opacity: 0.5;
}

.empty-title {
  font-size: 16px;
  color: #323233;
  margin-bottom: 8px;
  font-weight: 500;
}

.empty-description {
  font-size: 14px;
  color: #969799;
  margin-bottom: 24px;
  line-height: 1.6;
}

.empty-action {
  margin-top: 24px;
}
</style>

