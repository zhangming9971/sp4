<template>
  <el-breadcrumb separator="/" class="breadcrumb">
    <el-breadcrumb-item :to="{ path: '/' }">
      <el-icon><HomeFilled /></el-icon>
      <span>首页</span>
    </el-breadcrumb-item>
    <el-breadcrumb-item
      v-for="(item, index) in breadcrumbList"
      :key="index"
      :to="item.path && index < breadcrumbList.length - 1 ? item.path : undefined"
    >
      {{ item.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { HomeFilled } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

// 生成面包屑列表
const breadcrumbList = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  const list = []
  
  // 如果当前路由有meta.title，添加到列表
  if (route.meta && route.meta.title) {
    // 检查是否已经在matched中
    const isInMatched = matched.some(item => item.meta.title === route.meta.title)
    if (!isInMatched) {
      list.push({
        title: route.meta.title,
        path: route.path
      })
    }
  }
  
  // 从matched路由中提取面包屑
  matched.forEach((item, index) => {
    // 跳过根路由和首页
    if (item.path === '/' || item.path === '/dashboard') {
      return
    }
    
    // 如果当前路由的title已经在列表中，跳过
    if (list.some(b => b.title === item.meta.title)) {
      return
    }
    
    list.push({
      title: item.meta.title,
      path: item.path
    })
  })
  
  // 如果列表为空，尝试从菜单中查找
  if (list.length === 0 && userStore.userInfo?.menus) {
    const menuTitle = findMenuTitle(route.path, userStore.userInfo.menus)
    if (menuTitle) {
      list.push({
        title: menuTitle,
        path: route.path
      })
    }
  }
  
  return list
})

// 从菜单树中查找标题
function findMenuTitle(path, menus) {
  if (!menus || !Array.isArray(menus)) {
    return null
  }
  
  for (const menu of menus) {
    if (menu.path === path || path.startsWith(menu.path + '/')) {
      return menu.name || menu.title
    }
    
    if (menu.children && menu.children.length > 0) {
      const childTitle = findMenuTitle(path, menu.children)
      if (childTitle) {
        return childTitle
      }
    }
  }
  
  return null
}
</script>

<style scoped>
.breadcrumb {
  margin-bottom: 20px;
  padding: 10px 0;
}

.breadcrumb :deep(.el-breadcrumb__item) {
  display: flex;
  align-items: center;
}

.breadcrumb :deep(.el-icon) {
  margin-right: 4px;
}
</style>

