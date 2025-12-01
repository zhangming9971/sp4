<template>
  <van-tabbar
    v-if="showTab && tabList.length > 0"
    v-model="active"
    :fixed="fixed"
    :placeholder="placeholder"
    :border="border"
    :z-index="zIndex"
    :active-color="computedActiveColor"
    :inactive-color="computedInactiveColor"
    class="custom-tabbar"
  >
    <van-tabbar-item
      v-for="(item, index) in tabList"
      :key="item.id || index"
      :to="item.linkUrl || item.path"
      :icon="item.icon && !item.iconUrl ? item.icon : undefined"
      :badge="item.badge"
    >
      <template #icon>
        <img v-if="item.iconUrl" v-lazy="item.iconUrl" class="tabbar-icon" />
      </template>
      <span>{{ item.name }}</span>
    </van-tabbar-item>
  </van-tabbar>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
// Vant组件已在main.js中全局注册
import { useRoute } from 'vue-router'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 是否显示Tab（如果配置中有，优先使用配置）
  show: {
    type: Boolean,
    default: undefined
  },
  // Tab列表（如果提供，优先使用）
  list: {
    type: Array,
    default: () => []
  },
  // 是否固定在底部
  fixed: {
    type: Boolean,
    default: true
  },
  // 是否在固定定位时生成占位元素
  placeholder: {
    type: Boolean,
    default: true
  },
  // 是否显示外边框
  border: {
    type: Boolean,
    default: true
  },
  // 层级
  zIndex: {
    type: Number,
    default: 100
  },
  // 激活时的颜色
  activeColor: {
    type: String,
    default: undefined
  },
  // 未激活时的颜色
  inactiveColor: {
    type: String,
    default: undefined
  }
})

const route = useRoute()
const configStore = useConfigStore()

// 从配置获取Tab信息
const tabConfig = computed(() => configStore.tabConfig)

// 是否显示Tab
const showTab = computed(() => {
  if (props.show !== undefined) return props.show
  // 如果配置存在且有items，则显示Tab
  if (tabConfig.value && tabConfig.value.items && tabConfig.value.items.length > 0) {
    return true
  }
  return false
})

// Tab列表（转换字段名以匹配后端返回的数据结构）
const tabList = computed(() => {
  if (props.list && props.list.length > 0) return props.list
  
  // 后端返回的配置中，字段是 items，不是 tabList
  const items = tabConfig.value?.items || []
  
  // 转换字段名：path -> linkUrl, icon -> iconUrl (如果icon是字符串，则作为iconUrl)
  return items.map(item => ({
    ...item,
    linkUrl: item.path || item.linkUrl,
    iconUrl: typeof item.icon === 'string' && item.icon.includes('http') ? item.icon : undefined,
    // 如果icon是Vant图标名称（如 "home-o"），保留在icon字段中
    icon: typeof item.icon === 'string' && !item.icon.includes('http') ? item.icon : undefined
  }))
})

// 激活颜色
const computedActiveColor = computed(() => {
  if (props.activeColor) return props.activeColor
  return tabConfig.value?.activeColor || '#1989fa'
})

// 未激活颜色
const computedInactiveColor = computed(() => {
  if (props.inactiveColor) return props.inactiveColor
  return tabConfig.value?.inactiveColor || '#666666'
})

// 当前激活的Tab索引
const active = ref(0)

// 根据当前路由更新激活的Tab
watch(
  () => route.path,
  (path) => {
    const index = tabList.value.findIndex((item) => {
      const linkUrl = item.linkUrl || item.path
      if (linkUrl) {
        // 处理hash路由模式
        const normalizedPath = path.replace(/^#/, '')
        const normalizedLinkUrl = linkUrl.replace(/^#/, '')
        return normalizedPath === normalizedLinkUrl || normalizedPath.startsWith(normalizedLinkUrl)
      }
      return false
    })
    if (index !== -1) {
      active.value = index
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.custom-tabbar {
  background: #fff;
}

.tabbar-icon {
  width: 22px;
  height: 22px;
  object-fit: contain;
}
</style>

