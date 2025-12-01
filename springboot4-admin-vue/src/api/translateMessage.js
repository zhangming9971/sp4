import request from '@/utils/request'

/**
 * 翻译消息管理API
 */

/**
 * 获取翻译消息列表（分页）
 */
export function getTranslateMessageList(params) {
  return request({
    url: '/admin/system/translate-messages',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取翻译消息详情
 */
export function getTranslateMessageById(id) {
  return request({
    url: `/admin/system/translate-messages/${id}`,
    method: 'get'
  })
}

/**
 * 创建翻译消息
 */
export function createTranslateMessage(data) {
  return request({
    url: '/admin/system/translate-messages',
    method: 'post',
    data
  })
}

/**
 * 更新翻译消息
 */
export function updateTranslateMessage(id, data) {
  return request({
    url: `/admin/system/translate-messages/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除翻译消息
 */
export function deleteTranslateMessage(id) {
  return request({
    url: `/admin/system/translate-messages/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除翻译消息
 */
export function batchDeleteTranslateMessages(ids) {
  return request({
    url: '/admin/system/translate-messages/batch',
    method: 'delete',
    data: ids
  })
}

