/**
 * 消息相关API
 * 接口路径：/api/h5/message
 */

import request from '@/utils/request'

/**
 * 获取消息列表
 * @param {Object} params - 查询参数
 * @param {string} params.type - 消息类型（system, order等）
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getMessageList(params) {
  return request({
    url: '/api/h5/message',
    method: 'get',
    params
  })
}

/**
 * 获取消息详情
 * @param {number} id - 消息ID
 * @returns {Promise}
 */
export function getMessageDetail(id) {
  return request({
    url: `/api/h5/message/${id}`,
    method: 'get'
  })
}

/**
 * 标记消息为已读
 * @param {number|Array} ids - 消息ID或ID数组
 * @returns {Promise}
 */
export function markMessageRead(ids) {
  return request({
    url: '/api/h5/message/read',
    method: 'put',
    data: Array.isArray(ids) ? { ids } : { id: ids }
  })
}

/**
 * 删除消息
 * @param {number|Array} ids - 消息ID或ID数组
 * @returns {Promise}
 */
export function deleteMessage(ids) {
  return request({
    url: '/api/h5/message',
    method: 'delete',
    data: Array.isArray(ids) ? { ids } : { id: ids }
  })
}

/**
 * 获取未读消息数量
 * @returns {Promise}
 */
export function getUnreadCount() {
  return request({
    url: '/api/h5/message/unread-count',
    method: 'get'
  })
}

