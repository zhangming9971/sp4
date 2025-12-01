/**
 * 设备信息组合式函数
 */

import { ref, onMounted, onUnmounted } from 'vue'
import { getDeviceInfo, isMobile, isIOS, isAndroid, isWeChat, isAlipay, isTouchDevice } from '@/utils/device'

export function useDevice() {
  const deviceInfo = ref(getDeviceInfo())
  const windowWidth = ref(window.innerWidth)
  const windowHeight = ref(window.innerHeight)

  const updateWindowSize = () => {
    windowWidth.value = window.innerWidth
    windowHeight.value = window.innerHeight
    deviceInfo.value = getDeviceInfo()
  }

  onMounted(() => {
    window.addEventListener('resize', updateWindowSize)
    window.addEventListener('orientationchange', updateWindowSize)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', updateWindowSize)
    window.removeEventListener('orientationchange', updateWindowSize)
  })

  return {
    deviceInfo,
    windowWidth,
    windowHeight,
    isMobile: isMobile(),
    isIOS: isIOS(),
    isAndroid: isAndroid(),
    isWeChat: isWeChat(),
    isAlipay: isAlipay(),
    isTouchDevice: isTouchDevice()
  }
}

