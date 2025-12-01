<template>
  <!-- 有子菜单的情况 -->
  <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="getMenuIndex(menu)">
    <template #title>
      <el-icon v-if="menu.icon">
        <component :is="getIcon(menu.icon)" />
      </el-icon>
      <span>{{ menu.name }}</span>
    </template>
    <menu-item
      v-for="child in menu.children"
      :key="child.id"
      :menu="child"
    />
  </el-sub-menu>
  
  <!-- 没有子菜单的情况 -->
  <el-menu-item v-else :index="getMenuIndex(menu)">
    <el-icon v-if="menu.icon">
      <component :is="getIcon(menu.icon)" />
    </el-icon>
    <template #title>{{ menu.name }}</template>
  </el-menu-item>
</template>

<script setup>
import { defineProps } from 'vue'
import {
  Setting,
  User,
  UserFilled,
  Key,
  Document,
  Notebook,
  Tools,
  HomeFilled,
  Connection,
  Link,
  List
} from '@element-plus/icons-vue'

const props = defineProps({
  menu: {
    type: Object,
    required: true
  }
})

// 图标映射
const iconMap = {
  'system': Setting,
  'user': User,
  'peoples': UserFilled,
  'lock': Key,
  'document': Document,
  'dict': Notebook,
  'setting': Tools,
  'home': HomeFilled,
  'connection': Connection,
  'link': Link,
  'list': List
}

// 获取图标组件
const getIcon = (iconName) => {
  return iconMap[iconName] || Setting
}

// 获取菜单索引（用于路由）
const getMenuIndex = (menu) => {
  // 优先使用 path
  if (menu.path && menu.path !== '') {
    // 确保路径以 / 开头
    return menu.path.startsWith('/') ? menu.path : '/' + menu.path
  }
  // 如果 path 为空，尝试使用 code 转换为路径
  if (menu.code) {
    // 将 code 转换为路径，例如 system:user -> /system/user
    // 如果 code 是 system（父菜单），转换为 /system
    if (menu.code === 'system') {
      return '/system'
    }
    return '/' + menu.code.replace(/:/g, '/')
  }
  // 最后使用 id（作为唯一标识）
  return String(menu.id)
}
</script>

