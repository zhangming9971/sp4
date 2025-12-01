<template>
  <div class="skeleton-screen">
    <!-- Logo骨架 -->
    <div v-if="showLogo" class="skeleton-section">
      <Skeleton type="image" width="120px" height="40px" />
    </div>

    <!-- Banner骨架 -->
    <div v-if="showBanner" class="skeleton-section">
      <Skeleton type="image" width="100%" height="200px" />
    </div>

    <!-- Grid骨架 -->
    <div v-if="showGrid" class="skeleton-section">
      <div class="skeleton-grid" :style="gridStyle">
        <div v-for="i in gridCount" :key="i" class="skeleton-grid-item">
          <Skeleton type="avatar" width="40px" height="40px" :round="true" />
          <Skeleton type="text" width="60px" height="12px" />
        </div>
      </div>
    </div>

    <!-- 列表骨架 -->
    <div v-if="showList" class="skeleton-section">
      <div v-for="i in listCount" :key="i" class="skeleton-list-item">
        <Skeleton type="avatar" width="40px" height="40px" />
        <div class="skeleton-list-content">
          <Skeleton type="text" width="60%" height="16px" />
          <Skeleton type="text" width="40%" height="12px" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import Skeleton from './Skeleton.vue'

const props = defineProps({
  // 显示Logo骨架
  showLogo: {
    type: Boolean,
    default: false
  },
  // 显示Banner骨架
  showBanner: {
    type: Boolean,
    default: false
  },
  // 显示Grid骨架
  showGrid: {
    type: Boolean,
    default: false
  },
  // Grid列数
  gridColumns: {
    type: Number,
    default: 4
  },
  // Grid行数
  gridRows: {
    type: Number,
    default: 2
  },
  // 显示列表骨架
  showList: {
    type: Boolean,
    default: false
  },
  // 列表项数量
  listCount: {
    type: Number,
    default: 3
  }
})

const gridCount = computed(() => props.gridColumns * props.gridRows)

const gridStyle = computed(() => ({
  gridTemplateColumns: `repeat(${props.gridColumns}, 1fr)`,
  gap: '10px'
}))
</script>

<style scoped>
.skeleton-screen {
  padding: 10px;
  background: #fff;
}

.skeleton-section {
  margin-bottom: 10px;
  padding: 10px;
}

.skeleton-grid {
  display: grid;
  padding: 10px;
}

.skeleton-grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.skeleton-list-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.skeleton-list-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>

