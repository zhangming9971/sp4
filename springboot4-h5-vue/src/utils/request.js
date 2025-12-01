/**
 * Axios 请求封装
 * 适配H5项目，使用Vant的Toast和Dialog组件
 */

import axios from 'axios'
import dialog from '@/utils/dialog'
import toast from '@/utils/toast'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'
import { API_CONFIG } from '@/config'
import { getErrorMessage, getErrorCode, isNetworkError, isServerError, reportError } from '@/utils/error'

// 创建 axios 实例
const request = axios.create({
  baseURL: API_CONFIG.getBaseURL(),
  timeout: API_CONFIG.getTimeout(),
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 从 store 获取 token
    const authStore = useAuthStore()
    const token = authStore.token
    
    // 如果有 token，添加到请求头
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    // 添加请求时间戳（防止缓存）
    if (config.method === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now()
      }
    }
    
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    
    // 如果响应状态码是 200，返回完整的响应对象（包含 code、message、data）
    if (res.code === 200 || response.status === 200) {
      return res
    }
    
    // 处理业务错误
    if (res.code && res.code !== 200) {
      // Token 过期或无效
      if (res.code === 401 || res.code === 403) {
        dialog.confirm({
          title: '系统提示',
          message: '登录状态已过期，请重新登录',
          confirmButtonText: '重新登录',
          cancelButtonText: '取消'
        }).then(() => {
          const authStore = useAuthStore()
          authStore.logout()
          router.push('/auth/login')
        }).catch(() => {
          // 用户取消
        })
        return Promise.reject(new Error('登录状态已过期'))
      }
      
      // 其他业务错误
      toast.fail(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  (error) => {
    const errorCode = getErrorCode(error)
    const errorMessage = getErrorMessage(error)
    
    // 错误上报
    reportError(error, {
      url: error.config?.url,
      method: error.config?.method,
      params: error.config?.params,
      data: error.config?.data
    })
    
    // 处理网络错误 - 统一使用toast显示，不跳转页面
    if (isNetworkError(error)) {
      toast.fail(errorMessage, { duration: 3000 })
      return Promise.reject(error)
    }
    
    // 处理服务器错误（500-599）- 统一使用toast显示，不跳转页面
    if (isServerError(error)) {
      toast.fail(errorMessage, { duration: 3000 })
      return Promise.reject(error)
    }
    
    // 处理401未授权
    if (errorCode === 401 || errorCode === 403) {
      const authStore = useAuthStore()
      if (authStore.isLoggedIn) {
        dialog.confirm({
          title: '系统提示',
          message: '登录状态已过期，请重新登录',
          confirmButtonText: '重新登录',
          cancelButtonText: '取消'
        }).then(() => {
          authStore.logout()
          router.push({
            path: '/auth/login',
            query: { redirect: router.currentRoute.value.fullPath }
          })
        }).catch(() => {
          // 用户取消
        })
      } else {
        router.push('/auth/login')
      }
      return Promise.reject(error)
    }
    
    // 处理404错误
    if (errorCode === 404) {
      // 404错误通常不需要跳转，只显示提示
      toast.fail(errorMessage)
      return Promise.reject(error)
    }
    
    // 其他错误显示Toast提示
    toast.fail(errorMessage)
    
    return Promise.reject(error)
  }
)

export default request

