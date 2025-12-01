/**
 * 反馈相关API
 * 接口路径：/api/h5/feedback
 */

import request from '@/utils/request'

/**
 * 提交反馈
 * @param {Object} data - 反馈数据
 * @param {string} data.type - 反馈类型
 * @param {string} data.content - 反馈内容
 * @param {Array} data.images - 图片URL数组
 * @returns {Promise}
 */
export function submitFeedback(data) {
  return request({
    url: '/api/h5/feedback',
    method: 'post',
    data
  })
}

/**
 * 获取反馈列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getFeedbackList(params) {
  return request({
    url: '/api/h5/feedback',
    method: 'get',
    params
  })
}

/**
 * 获取反馈详情
 * @param {number} id - 反馈ID
 * @returns {Promise}
 */
export function getFeedbackDetail(id) {
  return request({
    url: `/api/h5/feedback/${id}`,
    method: 'get'
  })
}

