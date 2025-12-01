<template>
  <slot v-if="hasAccess"></slot>
</template>

<script setup>
import { computed } from 'vue'
import { hasPermission, hasRole, isLoggedIn } from '@/utils/permission'

const props = defineProps({
  permission: {
    type: [String, Array],
    default: null
  },
  role: {
    type: [String, Array],
    default: null
  },
  requireAll: {
    type: Boolean,
    default: false
  }
})

const hasAccess = computed(() => {
  // 检查登录状态
  if (!isLoggedIn()) {
    return false
  }

  // 检查权限
  if (props.permission) {
    if (props.requireAll) {
      const perms = Array.isArray(props.permission) ? props.permission : [props.permission]
      return perms.every(p => hasPermission(p))
    } else {
      if (!hasPermission(props.permission)) {
        return false
      }
    }
  }

  // 检查角色
  if (props.role) {
    if (props.requireAll) {
      const roles = Array.isArray(props.role) ? props.role : [props.role]
      return roles.every(r => hasRole(r))
    } else {
      if (!hasRole(props.role)) {
        return false
      }
    }
  }

  return true
})
</script>


