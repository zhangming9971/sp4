import request from '@/utils/request'

/**
 * 获取部门树形列表
 * @returns {Promise}
 */
export function getDeptTree() {
  return request({
    url: '/admin/system/depts/tree',
    method: 'get'
  })
}

/**
 * 获取所有部门列表
 * @returns {Promise}
 */
export function getAllDepts() {
  return request({
    url: '/admin/system/depts',
    method: 'get'
  })
}

/**
 * 获取部门详情
 * @param {number} id - 部门ID
 * @returns {Promise}
 */
export function getDeptById(id) {
  return request({
    url: `/admin/system/depts/${id}`,
    method: 'get'
  })
}

/**
 * 根据父部门ID获取子部门列表
 * @param {number} parentId - 父部门ID
 * @returns {Promise}
 */
export function getChildrenByParentId(parentId) {
  return request({
    url: `/admin/system/depts/parent/${parentId}`,
    method: 'get'
  })
}

/**
 * 创建部门
 * @param {Object} data - 部门数据
 * @returns {Promise}
 */
export function createDept(data) {
  return request({
    url: '/admin/system/depts',
    method: 'post',
    data
  })
}

/**
 * 更新部门
 * @param {number} id - 部门ID
 * @param {Object} data - 部门数据
 * @returns {Promise}
 */
export function updateDept(id, data) {
  return request({
    url: `/admin/system/depts/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除部门
 * @param {number} id - 部门ID
 * @returns {Promise}
 */
export function deleteDept(id) {
  return request({
    url: `/admin/system/depts/${id}`,
    method: 'delete'
  })
}

