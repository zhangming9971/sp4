import request from '@/utils/request'

/**
 * 查询资金记录
 * @param {Object} params 查询参数（包含pageNo, pageSize等）
 * @returns {Promise}
 */
export function getFundRecordList(params) {
  const { pageNo, pageSize, ...conditions } = params
  return request({
    url: '/admin/record/query',
    method: 'post',
    params: {
      recordType: 'FUND_FLOW',
      pageNo: pageNo || 1,
      pageSize: pageSize || 10
    },
    data: conditions
  })
}

/**
 * 导出资金记录
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function exportFundRecord(params) {
  const { pageNo, pageSize, ...conditions } = params
  return request({
    url: '/admin/record/export',
    method: 'post',
    params: {
      recordType: 'FUND_FLOW'
    },
    data: conditions,
    responseType: 'blob'
  })
}

