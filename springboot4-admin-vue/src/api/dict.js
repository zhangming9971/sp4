import request from '@/utils/request'

/**
 * 获取字典类型列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getDictList(params) {
  return request({
    url: '/admin/system/dicts',
    method: 'get',
    params
  })
}

/**
 * 获取启用的字典类型列表
 * @returns {Promise}
 */
export function getEnabledDictList() {
  return request({
    url: '/admin/system/dicts/enabled',
    method: 'get'
  })
}

/**
 * 获取字典类型详情
 * @param {number} id - 字典类型ID
 * @returns {Promise}
 */
export function getDictById(id) {
  return request({
    url: `/admin/system/dicts/${id}`,
    method: 'get'
  })
}

/**
 * 根据编码获取字典类型
 * @param {string} code - 字典编码
 * @returns {Promise}
 */
export function getDictByCode(code) {
  return request({
    url: `/admin/system/dicts/code/${code}`,
    method: 'get'
  })
}

/**
 * 创建字典类型
 * @param {Object} data - 字典类型数据
 * @returns {Promise}
 */
export function createDict(data) {
  return request({
    url: '/admin/system/dicts',
    method: 'post',
    data
  })
}

/**
 * 更新字典类型
 * @param {number} id - 字典类型ID
 * @param {Object} data - 字典类型数据
 * @returns {Promise}
 */
export function updateDict(id, data) {
  return request({
    url: `/admin/system/dicts/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除字典类型
 * @param {number} id - 字典类型ID
 * @returns {Promise}
 */
export function deleteDict(id) {
  return request({
    url: `/admin/system/dicts/${id}`,
    method: 'delete'
  })
}

/**
 * 获取字典项列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getDictItemList(params) {
  return request({
    url: '/admin/system/dict-items',
    method: 'get',
    params
  })
}

/**
 * 根据字典编码获取字典项列表
 * @param {string} dictCode - 字典编码
 * @returns {Promise}
 */
export function getDictItemsByCode(dictCode) {
  return request({
    url: `/admin/system/dict-items/dict-code/${dictCode}`,
    method: 'get'
  })
}

/**
 * 根据字典编码获取启用的字典项列表
 * @param {string} dictCode - 字典编码
 * @returns {Promise}
 */
export function getEnabledDictItemsByCode(dictCode) {
  return request({
    url: `/admin/system/dict-items/dict-code/${dictCode}/enabled`,
    method: 'get'
  })
}

/**
 * 根据字典ID获取字典项列表
 * @param {number} dictId - 字典ID
 * @returns {Promise}
 */
export function getDictItemsByDictId(dictId) {
  return request({
    url: `/admin/system/dict-items/dict-id/${dictId}`,
    method: 'get'
  })
}

/**
 * 获取字典项详情
 * @param {number} id - 字典项ID
 * @returns {Promise}
 */
export function getDictItemById(id) {
  return request({
    url: `/admin/system/dict-items/${id}`,
    method: 'get'
  })
}

/**
 * 创建字典项
 * @param {Object} data - 字典项数据
 * @returns {Promise}
 */
export function createDictItem(data) {
  return request({
    url: '/admin/system/dict-items',
    method: 'post',
    data
  })
}

/**
 * 更新字典项
 * @param {number} id - 字典项ID
 * @param {Object} data - 字典项数据
 * @returns {Promise}
 */
export function updateDictItem(id, data) {
  return request({
    url: `/admin/system/dict-items/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除字典项
 * @param {number} id - 字典项ID
 * @returns {Promise}
 */
export function deleteDictItem(id) {
  return request({
    url: `/admin/system/dict-items/${id}`,
    method: 'delete'
  })
}

