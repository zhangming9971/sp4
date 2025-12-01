import request from '@/utils/request'

/**
 * 用户代理关系管理API
 */

/**
 * 获取用户代理关系列表（分页）
 */
export function getUserAgentList(params) {
  return request({
    url: '/admin/user-agents/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取用户代理关系详情
 */
export function getUserAgentById(id) {
  return request({
    url: `/admin/user-agents/${id}`,
    method: 'get'
  })
}

/**
 * 根据用户ID获取代理关系
 */
export function getUserAgentByUserId(userId) {
  return request({
    url: `/admin/user-agents/user/${userId}`,
    method: 'get'
  })
}

/**
 * 根据代理ID获取所有被代理的用户列表
 */
export function getUsersByAgentId(agentId) {
  return request({
    url: `/admin/user-agents/agent/${agentId}/users`,
    method: 'get'
  })
}

/**
 * 建立用户代理关系
 */
export function bindAgent(data) {
  return request({
    url: '/admin/user-agents',
    method: 'post',
    data
  })
}

/**
 * 解除用户代理关系
 */
export function unbindAgent(userId) {
  return request({
    url: `/admin/user-agents/user/${userId}`,
    method: 'delete'
  })
}

/**
 * 删除用户代理关系
 */
export function deleteUserAgent(id) {
  return request({
    url: `/admin/user-agents/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除用户代理关系
 */
export function batchDeleteUserAgents(ids) {
  return request({
    url: '/admin/user-agents/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 获取代理的下级代理列表
 */
export function getSubAgentsByAgentId(agentId) {
  return request({
    url: `/admin/user-agents/agent/${agentId}/sub-agents`,
    method: 'get'
  })
}

/**
 * 获取代理的所有下级用户（包括多级代理的用户）
 */
export function getAllSubUsersByAgentId(agentId) {
  return request({
    url: `/admin/user-agents/agent/${agentId}/all-sub-users`,
    method: 'get'
  })
}

/**
 * 检查代理是否有权限管理指定用户
 */
export function checkPermission(agentId, userId) {
  return request({
    url: '/admin/user-agents/check-permission',
    method: 'get',
    params: { agentId, userId }
  })
}

