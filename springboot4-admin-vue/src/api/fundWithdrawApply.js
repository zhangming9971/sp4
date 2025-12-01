import request from '@/utils/request'

/**
 * 分页查询提现申请
 */
export function getWithdrawApplyList(params) {
  return request({
    url: '/admin/fund/withdraw-apply',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取提现申请
 */
export function getWithdrawApplyById(id) {
  return request({
    url: `/admin/fund/withdraw-apply/${id}`,
    method: 'get'
  })
}

/**
 * 审核提现申请
 */
export function auditWithdrawApply(id, data) {
  return request({
    url: `/admin/fund/withdraw-apply/${id}/audit`,
    method: 'put',
    data
  })
}

/**
 * 完成提现
 */
export function completeWithdrawApply(id) {
  return request({
    url: `/admin/fund/withdraw-apply/${id}/complete`,
    method: 'put'
  })
}

/**
 * 获取提现统计信息
 */
export function getWithdrawStatistics(params) {
  return request({
    url: '/admin/fund/withdraw-apply/statistics',
    method: 'get',
    params
  })
}

