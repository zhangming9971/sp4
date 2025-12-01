/**
 * HTTP 请求工具
 * 基于 axios 封装的请求方法
 */

import request from './request'

/**
 * GET 请求
 * @param {string} url - 请求地址
 * @param {Object} params - 请求参数
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function get(url, params = {}, config = {}) {
  return request({
    method: 'get',
    url,
    params,
    ...config
  })
}

/**
 * POST 请求
 * @param {string} url - 请求地址
 * @param {Object} data - 请求数据
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function post(url, data = {}, config = {}) {
  return request({
    method: 'post',
    url,
    data,
    ...config
  })
}

/**
 * PUT 请求
 * @param {string} url - 请求地址
 * @param {Object} data - 请求数据
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function put(url, data = {}, config = {}) {
  return request({
    method: 'put',
    url,
    data,
    ...config
  })
}

/**
 * DELETE 请求
 * @param {string} url - 请求地址
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function del(url, config = {}) {
  return request({
    method: 'delete',
    url,
    ...config
  })
}

/**
 * PATCH 请求
 * @param {string} url - 请求地址
 * @param {Object} data - 请求数据
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function patch(url, data = {}, config = {}) {
  return request({
    method: 'patch',
    url,
    data,
    ...config
  })
}

/**
 * 文件上传
 * @param {string} url - 上传地址
 * @param {FormData} formData - 表单数据
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function upload(url, formData, config = {}) {
  return request({
    method: 'post',
    url,
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    ...config
  })
}

/**
 * 文件下载
 * @param {string} url - 下载地址
 * @param {string} filename - 文件名
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export function download(url, filename, config = {}) {
  return request({
    method: 'get',
    url,
    responseType: 'blob',
    ...config
  }).then((blob) => {
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = filename
    link.click()
    window.URL.revokeObjectURL(link.href)
  })
}


