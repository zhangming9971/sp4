import request from '@/utils/request'

/**
 * 分页查询汇率配置
 */
export function getExchangeRateList(params) {
  return request({
    url: '/admin/fund/exchange-rate',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的汇率
 */
export function getEnabledExchangeRateList() {
  return request({
    url: '/admin/fund/exchange-rate/enabled',
    method: 'get'
  })
}

/**
 * 获取汇率
 */
export function getExchangeRate(fromFundTypeId, toFundTypeId) {
  return request({
    url: '/admin/fund/exchange-rate/rate',
    method: 'get',
    params: { fromFundTypeId, toFundTypeId }
  })
}

/**
 * 设置汇率
 */
export function setExchangeRate(data) {
  return request({
    url: '/admin/fund/exchange-rate',
    method: 'post',
    data
  })
}

/**
 * 更新汇率（通过API）
 */
export function updateExchangeRateFromApi() {
  return request({
    url: '/admin/fund/exchange-rate/update-from-api',
    method: 'put'
  })
}

/**
 * 获取汇率历史
 */
export function getExchangeRateHistory(exchangeRateId) {
  return request({
    url: `/admin/fund/exchange-rate/${exchangeRateId}/history`,
    method: 'get'
  })
}

/**
 * 计算转换金额
 */
export function calculateAmount(fromAmount, fromFundTypeId, toFundTypeId) {
  return request({
    url: '/admin/fund/exchange-rate/calculate',
    method: 'get',
    params: { fromAmount, fromFundTypeId, toFundTypeId }
  })
}

