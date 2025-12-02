import request from '@/utils/request'
import type { Server, ServerFilter, ServerResponse, ServerGroup } from '@/types/server'

// 获取服务器列表
export function getServerList(params: ServerFilter) {
  return request({
    url: '/servers',
    method: 'get',
    params
  }) as Promise<{ code: number; data: ServerResponse; message: string }>
}

// 获取服务器详情
export function getServerDetail(id: number) {
  return request({
    url: `/servers/${id}`,
    method: 'get'
  }) as Promise<{ code: number; data: Server; message: string }>
}

// 添加服务器
export function addServer(data: Omit<Server, 'id' | 'createdAt' | 'updatedAt'>) {
  return request({
    url: '/servers',
    method: 'post',
    data
  })
}

// 更新服务器
export function updateServer(id: number, data: Partial<Server>) {
  return request({
    url: `/servers/${id}`,
    method: 'put',
    data
  })
}

// 删除服务器
export function deleteServer(id: number) {
  return request({
    url: `/servers/${id}`,
    method: 'delete'
  })
}

// 批量操作服务器
export function batchOperationServers(data: {
  serverIds: number[]
  operation: string
  params?: Record<string, any>
}) {
  return request({
    url: '/servers/batch-operation',
    method: 'post',
    data
  })
}

// 获取服务器分组
export function getServerGroups() {
  return request({
    url: '/servers/groups',
    method: 'get'
  }) as Promise<{ code: number; data: ServerGroup[]; message: string }>
}

// 创建服务器分组
export function createServerGroup(data: Omit<ServerGroup, 'id' | 'createdAt' | 'updatedAt'>) {
  return request({
    url: '/servers/groups',
    method: 'post',
    data
  })
}

// 获取服务器监控数据
export function getServerMetrics(id: number, timeRange: string = '1h') {
  return request({
    url: `/servers/${id}/metrics`,
    method: 'get',
    params: { timeRange }
  })
}

// 初始化服务器
export function initializeServer(id: number) {
  return request({
    url: `/servers/${id}/initialize`,
    method: 'post'
  })
}

// 更新服务器分组
export function updateServerGroup(id: number, data: Partial<ServerGroup>) {
  return request({
    url: `/servers/groups/${id}`,
    method: 'put',
    data
  })
}

// 删除服务器分组
export function deleteServerGroup(id: number) {
  return request({
    url: `/servers/groups/${id}`,
    method: 'delete'
  })
}