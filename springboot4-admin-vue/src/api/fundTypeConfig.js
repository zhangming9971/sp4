import request from '@/utils/request'

/**
 * 分页查询资金类型配置
 */
export function getFundTypeConfigList(params) {
  return request({
    url: '/admin/fund/type-config',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的资金类型
 */
export function getEnabledFundTypeConfigList() {
  return request({
    url: '/admin/fund/type-config/enabled',
    method: 'get'
  })
}

/**
 * 根据分类查询资金类型
 */
export function getFundTypeConfigByCategory(category) {
  return request({
    url: `/admin/fund/type-config/category/${category}`,
    method: 'get'
  })
}

/**
 * 根据ID获取资金类型配置
 */
export function getFundTypeConfigById(id) {
  return request({
    url: `/admin/fund/type-config/${id}`,
    method: 'get'
  })
}

/**
 * 创建资金类型配置
 */
export function createFundTypeConfig(data) {
  return request({
    url: '/admin/fund/type-config',
    method: 'post',
    data
  })
}

/**
 * 更新资金类型配置
 */
export function updateFundTypeConfig(id, data) {
  return request({
    url: `/admin/fund/type-config/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除资金类型配置
 */
export function deleteFundTypeConfig(id) {
  return request({
    url: `/admin/fund/type-config/${id}`,
    method: 'delete'
  })
}

/**
 * 初始化预设币种数据
 */
export function initDefaultCurrencies() {
  return request({
    url: '/admin/fund/type-config/init-default',
    method: 'post'
  })
}

/**
 * 批量导入币种数据
 */
export function batchImportCurrencies(data) {
  return request({
    url: '/admin/fund/type-config/batch-import',
    method: 'post',
    data
  })
}

