import request from '@/utils/request'

/**
 * 获取资金配置
 * @param {string} category - 配置分类: transfer/recharge/withdraw
 * @param {string} scope - 作用域: global/{fundTypeCode}/user/{userId}
 */
export function getFundConfig(category, scope) {
  return request({
    url: `/admin/fund/config/${category}/${scope}`,
    method: 'get'
  })
}

/**
 * 设置资金配置
 * @param {string} category - 配置分类
 * @param {string} scope - 作用域
 * @param {object} config - 配置对象
 */
export function setFundConfig(category, scope, config) {
  return request({
    url: `/admin/fund/config/${category}/${scope}`,
    method: 'put',
    data: config
  })
}

/**
 * 获取资金配置列表
 * @param {object} params - 查询参数
 */
export function getFundConfigList(params) {
  return request({
    url: '/admin/fund/config/list',
    method: 'get',
    params
  })
}

