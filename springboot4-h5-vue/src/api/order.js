/**
 * 订单相关API
 * 接口路径：/api/h5/order
 */

import request from '@/utils/request'

/**
 * 获取订单列表
 * @param {Object} params - 查询参数
 * @param {string} params.status - 订单状态
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getOrderList(params) {
  return request({
    url: '/api/h5/order',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情
 * @param {number} id - 订单ID
 * @returns {Promise}
 */
export function getOrderDetail(id) {
  return request({
    url: `/api/h5/order/${id}`,
    method: 'get'
  })
}

/**
 * 创建订单
 * @param {Object} data - 订单数据
 * @returns {Promise}
 */
export function createOrder(data) {
  return request({
    url: '/api/h5/order',
    method: 'post',
    data
  })
}

/**
 * 取消订单
 * @param {number} id - 订单ID
 * @returns {Promise}
 */
export function cancelOrder(id) {
  return request({
    url: `/api/h5/order/${id}/cancel`,
    method: 'put'
  })
}

/**
 * 确认收货
 * @param {number} id - 订单ID
 * @returns {Promise}
 */
export function confirmOrder(id) {
  return request({
    url: `/api/h5/order/${id}/confirm`,
    method: 'put'
  })
}

