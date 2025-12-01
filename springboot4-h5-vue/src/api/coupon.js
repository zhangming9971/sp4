/**
 * 优惠券相关API
 * 接口路径：/api/h5/coupon
 */

import request from '@/utils/request'

/**
 * 获取优惠券列表
 * @param {Object} params - 查询参数
 * @param {string} params.status - 优惠券状态（available, used, expired）
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getCouponList(params) {
  return request({
    url: '/api/h5/coupon',
    method: 'get',
    params
  })
}

/**
 * 获取可用优惠券列表
 * @param {Object} params - 查询参数
 * @param {number} params.amount - 订单金额（用于筛选可用优惠券）
 * @returns {Promise}
 */
export function getAvailableCoupons(params) {
  return request({
    url: '/api/h5/coupon/available',
    method: 'get',
    params
  })
}

/**
 * 领取优惠券
 * @param {number} couponId - 优惠券ID
 * @returns {Promise}
 */
export function receiveCoupon(couponId) {
  return request({
    url: `/api/h5/coupon/${couponId}/receive`,
    method: 'post'
  })
}

/**
 * 获取优惠券详情
 * @param {number} id - 优惠券ID
 * @returns {Promise}
 */
export function getCouponDetail(id) {
  return request({
    url: `/api/h5/coupon/${id}`,
    method: 'get'
  })
}

