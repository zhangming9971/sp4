import request from '@/utils/request'

/**
 * 执行单个资金操作
 * @param {Object} data 操作请求数据
 * @returns {Promise}
 */
export function executeFundOperation(data) {
  return request({
    url: '/admin/fund/operation/execute',
    method: 'post',
    data
  })
}

/**
 * 批量执行资金操作
 * @param {Array} data 操作请求数据列表
 * @returns {Promise}
 */
export function batchExecuteFundOperations(data) {
  return request({
    url: '/admin/fund/operation/batch',
    method: 'post',
    data
  })
}

