/**
 * 消息状态管理（Pinia Store）
 * 管理消息列表、未读数量等
 */

import { defineStore } from 'pinia'
import { getMessageList, getUnreadCount, markMessageRead, deleteMessage } from '@/api/message'
import { cache } from '@/utils/cache'
import { CACHE_CONFIG } from '@/config'
import logger from '@/utils/logger'

export const useMessageStore = defineStore('message', {
  state: () => ({
    messageList: [],
    unreadCount: 0,
    loading: false,
    error: null
  }),

  getters: {
    // 系统消息
    systemMessages: (state) => state.messageList.filter(msg => msg.type === 'system'),
    // 订单消息
    orderMessages: (state) => state.messageList.filter(msg => msg.type === 'order'),
    // 未读消息
    unreadMessages: (state) => state.messageList.filter(msg => !msg.read),
    // 是否有未读消息
    hasUnread: (state) => state.unreadCount > 0
  },

  actions: {
    /**
     * 获取消息列表
     * @param {Object} params - 查询参数
     * @returns {Promise}
     */
    async fetchMessageList(params = {}) {
      this.loading = true
      this.error = null

      try {
        const res = await getMessageList(params)
        if (res && res.code === 200 && res.data) {
          this.messageList = res.data.list || res.data || []
          this.loading = false
          return Promise.resolve(this.messageList)
        } else {
          throw new Error(res?.message || '获取消息列表失败')
        }
      } catch (error) {
        logger.error('获取消息列表失败:', error)
        this.error = error.message || '获取消息列表失败'
        this.loading = false
        return Promise.reject(error)
      }
    },

    /**
     * 获取未读消息数量
     * @returns {Promise}
     */
    async fetchUnreadCount() {
      try {
        const res = await getUnreadCount()
        if (res && res.code === 200 && res.data) {
          this.unreadCount = res.data.count || res.data || 0
          return Promise.resolve(this.unreadCount)
        } else {
          throw new Error(res?.message || '获取未读数量失败')
        }
      } catch (error) {
        logger.error('获取未读数量失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 标记消息为已读
     * @param {number|Array} ids - 消息ID或ID数组
     * @returns {Promise}
     */
    async markAsRead(ids) {
      try {
        const res = await markMessageRead(ids)
        if (res && res.code === 200) {
          // 更新本地状态
          const idArray = Array.isArray(ids) ? ids : [ids]
          this.messageList.forEach(msg => {
            if (idArray.includes(msg.id)) {
              msg.read = true
            }
          })
          // 更新未读数量
          await this.fetchUnreadCount()
          return Promise.resolve(res)
        } else {
          throw new Error(res?.message || '标记已读失败')
        }
      } catch (error) {
        logger.error('标记已读失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 删除消息
     * @param {number|Array} ids - 消息ID或ID数组
     * @returns {Promise}
     */
    async removeMessage(ids) {
      try {
        const res = await deleteMessage(ids)
        if (res && res.code === 200) {
          // 更新本地状态
          const idArray = Array.isArray(ids) ? ids : [ids]
          this.messageList = this.messageList.filter(msg => !idArray.includes(msg.id))
          // 更新未读数量
          await this.fetchUnreadCount()
          return Promise.resolve(res)
        } else {
          throw new Error(res?.message || '删除消息失败')
        }
      } catch (error) {
        logger.error('删除消息失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 初始化消息数据
     * @returns {Promise}
     */
    async initMessages() {
      try {
        await Promise.all([
          this.fetchMessageList(),
          this.fetchUnreadCount()
        ])
      } catch (error) {
        logger.warn('初始化消息数据失败:', error)
      }
    }
  }
})

