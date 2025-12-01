/**
 * 角色指令
 * v-role="'admin'"
 * v-role="['admin', 'manager']"
 */

import { hasRole } from '@/utils/permission'

export default {
  mounted(el, binding) {
    const { value } = binding
    
    if (value) {
      const hasUserRole = hasRole(value)
      if (!hasUserRole) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  },
  updated(el, binding) {
    const { value } = binding
    
    if (value) {
      const hasUserRole = hasRole(value)
      if (!hasUserRole) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  }
}


