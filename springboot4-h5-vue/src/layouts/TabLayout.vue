<template>
  <div class="tab-layout">
    <router-view />
    <TabBar />
  </div>
</template>

<script setup>
import TabBar from '@/components/TabBar.vue'
</script>

<style scoped>
.tab-layout {
  min-height: 100vh;
  padding-bottom: 60px; /* 为TabBar留出空间 */
}
</style>

