import request from '@/utils/request'

/**
 * 分页查询充值申请
 */
export function getRechargeApplyList(params) {
  return request({
    url: '/admin/fund/recharge-apply',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取充值申请
 */
export function getRechargeApplyById(id) {
  return request({
    url: `/admin/fund/recharge-apply/${id}`,
    method: 'get'
  })
}

/**
 * 审核充值申请
 */
export function auditRechargeApply(id, data) {
  return request({
    url: `/admin/fund/recharge-apply/${id}/audit`,
    method: 'put',
    data
  })
}

/**
 * 获取充值统计信息
 */
export function getRechargeStatistics(params) {
  return request({
    url: '/admin/fund/recharge-apply/statistics',
    method: 'get',
    params
  })
}

