/**
 * 地址相关API
 * 接口路径：/api/h5/address
 */

import request from '@/utils/request'

/**
 * 获取地址列表
 * @returns {Promise}
 */
export function getAddressList() {
  return request({
    url: '/api/h5/address',
    method: 'get'
  })
}

/**
 * 获取地址详情
 * @param {number} id - 地址ID
 * @returns {Promise}
 */
export function getAddressDetail(id) {
  return request({
    url: `/api/h5/address/${id}`,
    method: 'get'
  })
}

/**
 * 创建地址
 * @param {Object} data - 地址数据
 * @param {string} data.name - 收货人姓名
 * @param {string} data.phone - 收货人电话
 * @param {string} data.province - 省份
 * @param {string} data.city - 城市
 * @param {string} data.district - 区县
 * @param {string} data.detail - 详细地址
 * @param {boolean} data.isDefault - 是否默认地址
 * @returns {Promise}
 */
export function createAddress(data) {
  return request({
    url: '/api/h5/address',
    method: 'post',
    data
  })
}

/**
 * 更新地址
 * @param {number} id - 地址ID
 * @param {Object} data - 地址数据
 * @returns {Promise}
 */
export function updateAddress(id, data) {
  return request({
    url: `/api/h5/address/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除地址
 * @param {number} id - 地址ID
 * @returns {Promise}
 */
export function deleteAddress(id) {
  return request({
    url: `/api/h5/address/${id}`,
    method: 'delete'
  })
}

/**
 * 设置默认地址
 * @param {number} id - 地址ID
 * @returns {Promise}
 */
export function setDefaultAddress(id) {
  return request({
    url: `/api/h5/address/${id}/default`,
    method: 'put'
  })
}

