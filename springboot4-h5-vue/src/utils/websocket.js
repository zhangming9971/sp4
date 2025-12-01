/**
 * WebSocket工具类
 * 用于管理WebSocket连接，支持自动重连、心跳检测、消息订阅
 */

import logger from './logger'
import { useAuthStore } from '@/stores/auth'

class WebSocketManager {
  constructor() {
    this.ws = null
    this.url = ''
    this.reconnectTimer = null
    this.heartbeatTimer = null
    this.reconnectCount = 0
    this.maxReconnectCount = 5
    this.reconnectDelay = 3000
    this.heartbeatInterval = 30000 // 30秒
    this.subscribers = new Map() // 订阅者：{ event: [callback1, callback2] }
    this.isManualClose = false
    this.listeners = {
      open: [],
      close: [],
      error: [],
      message: []
    }
  }

  /**
   * 连接WebSocket
   * @param {string} url - WebSocket地址
   * @param {Object} options - 配置选项
   */
  connect(url, options = {}) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      logger.warn('WebSocket已连接')
      return
    }

    this.url = url
    this.maxReconnectCount = options.maxReconnectCount || 5
    this.reconnectDelay = options.reconnectDelay || 3000
    this.heartbeatInterval = options.heartbeatInterval || 30000
    this.isManualClose = false

    try {
      // 如果有token，添加到URL参数
      const authStore = useAuthStore()
      const token = authStore.token
      const wsUrl = token ? `${url}?token=${token}` : url

      this.ws = new WebSocket(wsUrl)

      this.ws.onopen = (event) => {
        logger.info('WebSocket连接成功')
        this.reconnectCount = 0
        this.startHeartbeat()
        this.listeners.open.forEach(cb => cb(event))
      }

      this.ws.onclose = (event) => {
        logger.warn('WebSocket连接关闭', event)
        this.stopHeartbeat()
        this.listeners.close.forEach(cb => cb(event))

        // 如果不是手动关闭，尝试重连
        if (!this.isManualClose && this.reconnectCount < this.maxReconnectCount) {
          this.reconnect()
        }
      }

      this.ws.onerror = (event) => {
        logger.error('WebSocket错误', event)
        this.listeners.error.forEach(cb => cb(event))
      }

      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          this.handleMessage(data)
          this.listeners.message.forEach(cb => cb(data))
        } catch (error) {
          logger.error('WebSocket消息解析失败', error, event.data)
        }
      }
    } catch (error) {
      logger.error('WebSocket连接失败', error)
      throw error
    }
  }

  /**
   * 处理接收到的消息
   */
  handleMessage(data) {
    // 处理心跳响应
    if (data.type === 'pong') {
      return
    }

    // 处理价格更新
    if (data.type === 'price_update') {
      const callbacks = this.subscribers.get('price_update') || []
      callbacks.forEach(cb => cb(data.data))
      return
    }

    // 处理其他事件
    if (data.event) {
      const callbacks = this.subscribers.get(data.event) || []
      callbacks.forEach(cb => cb(data.data))
    }
  }

  /**
   * 发送消息
   */
  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      const message = typeof data === 'string' ? data : JSON.stringify(data)
      this.ws.send(message)
    } else {
      logger.warn('WebSocket未连接，无法发送消息')
    }
  }

  /**
   * 订阅事件
   */
  subscribe(event, callback) {
    if (!this.subscribers.has(event)) {
      this.subscribers.set(event, [])
    }
    this.subscribers.get(event).push(callback)

    // 如果是价格更新，发送订阅消息
    if (event === 'price_update' && this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.send({
        type: 'subscribe',
        event: 'price_update'
      })
    }
  }

  /**
   * 取消订阅
   */
  unsubscribe(event, callback) {
    if (this.subscribers.has(event)) {
      const callbacks = this.subscribers.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }

      // 如果没有订阅者了，发送取消订阅消息
      if (callbacks.length === 0) {
        this.subscribers.delete(event)
        if (event === 'price_update' && this.ws && this.ws.readyState === WebSocket.OPEN) {
          this.send({
            type: 'unsubscribe',
            event: 'price_update'
          })
        }
      }
    }
  }

  /**
   * 订阅币种价格
   */
  subscribePrices(symbols) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.send({
        type: 'subscribe_prices',
        symbols: Array.isArray(symbols) ? symbols : [symbols]
      })
    }
  }

  /**
   * 取消订阅币种价格
   */
  unsubscribePrices(symbols) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.send({
        type: 'unsubscribe_prices',
        symbols: Array.isArray(symbols) ? symbols : [symbols]
      })
    }
  }

  /**
   * 开始心跳
   */
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.send({ type: 'ping' })
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 重连
   */
  reconnect() {
    if (this.reconnectTimer) {
      return
    }

    this.reconnectCount++
    logger.info(`WebSocket重连中... (${this.reconnectCount}/${this.maxReconnectCount})`)

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this.connect(this.url)
    }, this.reconnectDelay)
  }

  /**
   * 关闭连接
   */
  close() {
    this.isManualClose = true
    this.stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.subscribers.clear()
  }

  /**
   * 获取连接状态
   */
  getState() {
    if (!this.ws) {
      return WebSocket.CONNECTING
    }
    return this.ws.readyState
  }

  /**
   * 是否已连接
   */
  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }

  /**
   * 添加事件监听器
   */
  on(event, callback) {
    if (this.listeners[event]) {
      this.listeners[event].push(callback)
    }
  }

  /**
   * 移除事件监听器
   */
  off(event, callback) {
    if (this.listeners[event]) {
      const index = this.listeners[event].indexOf(callback)
      if (index > -1) {
        this.listeners[event].splice(index, 1)
      }
    }
  }
}

// 创建单例
const wsManager = new WebSocketManager()

export default wsManager

