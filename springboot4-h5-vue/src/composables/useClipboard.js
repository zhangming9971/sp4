/**
 * 剪贴板组合式函数
 */

import { ref } from 'vue'
import { copyToClipboard, readFromClipboard } from '@/utils/copy'
import toast from '@/utils/toast'

export function useClipboard() {
  const isSupported = ref(
    navigator.clipboard !== undefined || document.execCommand !== undefined
  )

  const copy = async (text, showSuccessToast = true) => {
    if (!isSupported.value) {
      toast.fail('当前浏览器不支持剪贴板操作')
      return false
    }

    const success = await copyToClipboard(text)
    
    if (success && showSuccessToast) {
      toast.success('已复制到剪贴板')
    } else if (!success) {
      toast.fail('复制失败')
    }

    return success
  }

  const read = async () => {
    if (!isSupported.value) {
      toast.fail('当前浏览器不支持剪贴板操作')
      return ''
    }

    return await readFromClipboard()
  }

  return {
    isSupported,
    copy,
    read
  }
}

