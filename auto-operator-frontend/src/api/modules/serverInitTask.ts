import request from '@/utils/request'

export interface ServerInitTask {
  id?: number
  name: string
  description?: string
  type: 'SYSTEM_CONFIG' | 'SECURITY_HARDENING' | 'SOFTWARE_INSTALL' | 'NETWORK_CONFIG' | 'USER_MANAGEMENT' | 'CUSTOM'
  status: 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | 'PARTIAL_SUCCESS' | 'PARTIAL_FAILED' | 'STOPPED'
  script?: string
  parameters?: string
  timeoutSeconds?: number
  maxRetries?: number
  retryCount?: number
  createdBy?: string
  createTime?: string
  updateTime?: string
  executeTime?: string
  completeTime?: string
  servers?: Server[]
  executions?: ServerInitExecution[]
  successCount?: number
  failureCount?: number
  runningCount?: number
  serverCount?: number
}

export interface ServerInitTaskCreateRequest {
  name: string
  description?: string
  type: 'SYSTEM_CONFIG' | 'SECURITY_HARDENING' | 'SOFTWARE_INSTALL' | 'NETWORK_CONFIG' | 'USER_MANAGEMENT' | 'CUSTOM'
  script: string
  parameters?: string
  timeoutSeconds?: number
  maxRetries?: number
  serverIds: number[]
}

export interface ServerInitTaskUpdateRequest {
  name: string
  description?: string
  script: string
  parameters?: string
  timeoutSeconds?: number
  maxRetries?: number
  serverIds?: number[]
}

export interface ServerInitTaskExecuteRequest {
  taskId: number
  serverIds?: number[]
  parameters?: string
}

export interface ServerInitExecution {
  id?: number
  taskId?: number
  taskName?: string
  server?: Server
  status: 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | 'PARTIAL_SUCCESS' | 'PARTIAL_FAILED' | 'STOPPED'
  output?: string
  error?: string
  exitCode?: number
  startTime?: string
  updateTime?: string
  endTime?: string
  duration?: number
  retryCount?: number
}

export interface Server {
  id?: number
  name: string
  host: string
  port: number
  username: string
  status: 'ONLINE' | 'OFFLINE' | 'UNKNOWN'
  osType?: string
  osVersion?: string
  cpuCores?: number
  memory?: number
  disk?: number
  lastCheckTime?: string
}

export interface ServerInitTaskListResponse {
  id?: number
  name: string
  description?: string
  type: 'SYSTEM_CONFIG' | 'SECURITY_HARDENING' | 'SOFTWARE_INSTALL' | 'NETWORK_CONFIG' | 'USER_MANAGEMENT' | 'CUSTOM'
  status: 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | 'PARTIAL_SUCCESS' | 'PARTIAL_FAILED' | 'STOPPED'
  retryCount?: number
  maxRetries?: number
  createTime?: string
  executeTime?: string
  completeTime?: string
  createdBy?: string
  serverCount?: number
  successCount?: number
  failureCount?: number
  runningCount?: number
}

export interface ServerInitTaskDetailResponse extends ServerInitTask {
}

export interface ServerInitExecutionResponse extends ServerInitExecution {
}

export interface PageResponse<T> {
  items: T[]
  total: number
  totalPages: number
  page: number
  size: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 创建服务器初始化任务
export function createServerInitTask(data: ServerInitTaskCreateRequest) {
  return request({
    url: '/api/v1/server-init-tasks',
    method: 'post',
    data
  })
}

// 更新服务器初始化任务
export function updateServerInitTask(id: number, data: ServerInitTaskUpdateRequest) {
  return request({
    url: `/api/v1/server-init-tasks/${id}`,
    method: 'put',
    data
  })
}

// 删除服务器初始化任务
export function deleteServerInitTask(id: number) {
  return request({
    url: `/api/v1/server-init-tasks/${id}`,
    method: 'delete'
  })
}

// 获取服务器初始化任务详情
export function getServerInitTaskDetail(id: number) {
  return request({
    url: `/api/v1/server-init-tasks/${id}`,
    method: 'get'
  })
}

// 获取服务器初始化任务列表
export function getServerInitTaskList(params: {
  status?: string
  type?: string
  name?: string
  page?: number
  size?: number
}) {
  return request({
    url: '/api/v1/server-init-tasks',
    method: 'get',
    params
  })
}

// 执行服务器初始化任务
export function executeServerInitTask(id: number, data: ServerInitTaskExecuteRequest) {
  return request({
    url: `/api/v1/server-init-tasks/${id}/execute`,
    method: 'post',
    data
  })
}

// 停止服务器初始化任务
export function stopServerInitTask(id: number) {
  return request({
    url: `/api/v1/server-init-tasks/${id}/stop`,
    method: 'post'
  })
}

// 重试服务器初始化任务
export function retryServerInitTask(id: number) {
  return request({
    url: `/api/v1/server-init-tasks/${id}/retry`,
    method: 'post'
  })
}

// 获取任务执行结果
export function getServerInitTaskExecutions(id: number) {
  return request({
    url: `/api/v1/server-init-tasks/${id}/executions`,
    method: 'get'
  })
}

// 获取服务器执行结果
export function getServerInitExecutions(serverId: number) {
  return request({
    url: `/api/v1/server-init-tasks/servers/${serverId}/executions`,
    method: 'get'
  })
}

// 获取所有任务类型
export function getServerInitTaskTypes() {
  return request({
    url: '/api/v1/server-init-tasks/types',
    method: 'get'
  })
}

// 获取所有任务状态
export function getServerInitTaskStatuses() {
  return request({
    url: '/api/v1/server-init-tasks/statuses',
    method: 'get'
  })
}