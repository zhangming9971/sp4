/**
 * 权限指令
 * v-permission="'system:user:add'"
 * v-permission="['system:user:add', 'system:user:edit']"
 */

import { hasPermission } from '@/utils/permission'

export default {
  mounted(el, binding) {
    const { value } = binding
    
    if (value) {
      const hasPerm = hasPermission(value)
      if (!hasPerm) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  },
  updated(el, binding) {
    const { value } = binding
    
    if (value) {
      const hasPerm = hasPermission(value)
      if (!hasPerm) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  }
}


