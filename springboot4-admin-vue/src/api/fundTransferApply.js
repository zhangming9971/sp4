import request from '@/utils/request'

/**
 * 分页查询划转申请
 */
export function getTransferApplyList(params) {
  return request({
    url: '/admin/fund/transfer-apply',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取划转申请
 */
export function getTransferApplyById(id) {
  return request({
    url: `/admin/fund/transfer-apply/${id}`,
    method: 'get'
  })
}

/**
 * 审核划转申请
 */
export function auditTransferApply(id, data) {
  return request({
    url: `/admin/fund/transfer-apply/${id}/audit`,
    method: 'put',
    data
  })
}

