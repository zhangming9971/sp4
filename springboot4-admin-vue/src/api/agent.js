import request from '@/utils/request'

/**
 * 代理管理API
 */

/**
 * 获取代理列表（分页）
 */
export function getAgentList(params) {
  return request({
    url: '/admin/agents/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取代理详情
 */
export function getAgentById(id) {
  return request({
    url: `/admin/agents/${id}`,
    method: 'get'
  })
}

/**
 * 创建代理
 */
export function createAgent(data) {
  return request({
    url: '/admin/agents',
    method: 'post',
    data
  })
}

/**
 * 更新代理
 */
export function updateAgent(id, data) {
  return request({
    url: `/admin/agents/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除代理
 */
export function deleteAgent(id) {
  return request({
    url: `/admin/agents/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除代理
 */
export function batchDeleteAgents(ids) {
  return request({
    url: '/admin/agents/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 修改代理状态
 */
export function updateAgentStatus(id, status) {
  return request({
    url: `/admin/agents/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取下级代理列表
 */
export function getSubAgents(id) {
  return request({
    url: `/admin/agents/${id}/sub-agents`,
    method: 'get'
  })
}

/**
 * 获取所有下级代理（包括多级）
 */
export function getAllSubAgents(id) {
  return request({
    url: `/admin/agents/${id}/all-sub-agents`,
    method: 'get'
  })
}

/**
 * 重新生成邀请码
 */
export function regenerateInviteCode(id) {
  return request({
    url: `/admin/agents/${id}/regenerate-invite-code`,
    method: 'put'
  })
}

