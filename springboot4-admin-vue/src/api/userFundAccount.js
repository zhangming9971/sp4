import request from '@/utils/request'

/**
 * 分页查询用户资金账户
 */
export function getUserFundAccountList(params) {
  return request({
    url: '/admin/fund/account',
    method: 'get',
    params
  })
}

/**
 * 获取用户的所有账户
 */
export function getUserFundAccountsByUserId(userId) {
  return request({
    url: `/admin/fund/account/user/${userId}`,
    method: 'get'
  })
}

/**
 * 获取或创建账户
 */
export function getOrCreateAccount(userId, fundTypeId) {
  return request({
    url: `/admin/fund/account/user/${userId}/fund-type/${fundTypeId}`,
    method: 'get'
  })
}

/**
 * 赠送资金（管理员操作）
 */
export function giftFund(data) {
  return request({
    url: '/admin/fund/account/gift',
    method: 'post',
    data
  })
}

