import request from '@/utils/request'

export interface BatchTask {
  id?: number
  name: string
  description?: string
  type: string
  status: string
  command?: string
  script?: string
  timeoutSeconds?: number
  retryCount?: number
  maxRetries?: number
  parameters?: string
  createTime?: string
  updateTime?: string
  executeTime?: string
  completeTime?: string
  createdBy?: string
}

export interface BatchTaskCreateRequest {
  name: string
  description?: string
  type: string
  command?: string
  script?: string
  timeoutSeconds?: number
  maxRetries?: number
  parameters?: string
  serverIds: number[]
}

export interface BatchTaskUpdateRequest {
  name: string
  description?: string
  command?: string
  script?: string
  timeoutSeconds?: number
  maxRetries?: number
  parameters?: string
  serverIds?: number[]
}

export interface BatchTaskExecuteRequest {
  taskId: number
  serverIds?: number[]
  parameters?: string
}

export interface BatchTaskExecution {
  id: number
  taskId: number
  server: {
    id: number
    name: string
    host: string
    port: number
    username: string
    status: string
    osType: string
    osVersion: string
    cpuCores: string
    memory: string
    disk: string
  }
  status: string
  output?: string
  error?: string
  exitCode: number
  startTime: string
  updateTime: string
  endTime?: string
  duration: number
  retryCount: number
}

export interface BatchTaskDetail {
  id: number
  name: string
  description?: string
  type: string
  status: string
  command?: string
  script?: string
  timeoutSeconds: number
  retryCount: number
  maxRetries: number
  parameters?: string
  createTime: string
  updateTime: string
  executeTime?: string
  completeTime?: string
  createdBy: string
  executions: BatchTaskExecution[]
  servers: any[]
}

export interface BatchTaskListItem {
  id: number
  name: string
  description?: string
  type: string
  status: string
  retryCount: number
  maxRetries: number
  createTime: string
  executeTime?: string
  completeTime?: string
  createdBy: string
  serverCount: number
  successCount: number
  failureCount: number
  runningCount: number
}

export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: number
  success: boolean
}

// 创建批量任务
export function createBatchTask(data: BatchTaskCreateRequest) {
  return request.post<ApiResponse<number>>('/api/batch-task', data)
}

// 更新批量任务
export function updateBatchTask(id: number, data: BatchTaskUpdateRequest) {
  return request.put<ApiResponse<void>>(`/api/batch-task/${id}`, data)
}

// 删除批量任务
export function deleteBatchTask(id: number) {
  return request.delete<ApiResponse<void>>(`/api/batch-task/${id}`)
}

// 获取批量任务详情
export function getBatchTaskDetail(id: number) {
  return request.get<ApiResponse<BatchTaskDetail>>(`/api/batch-task/${id}`)
}

// 获取批量任务列表
export function getBatchTaskList(params: {
  name?: string
  type?: string
  status?: string
  page: number
  size: number
}) {
  return request.get<ApiResponse<PageResult<BatchTaskListItem>>>('/api/batch-task', { params })
}

// 执行批量任务
export function executeBatchTask(data: BatchTaskExecuteRequest) {
  return request.post<ApiResponse<void>>('/api/batch-task/execute', data)
}

// 停止批量任务
export function stopBatchTask(id: number) {
  return request.post<ApiResponse<void>>(`/api/batch-task/${id}/stop`)
}

// 重试批量任务
export function retryBatchTask(id: number) {
  return request.post<ApiResponse<void>>(`/api/batch-task/${id}/retry`)
}

// 获取任务执行结果
export function getTaskExecutionResult(id: number) {
  return request.get<ApiResponse<BatchTaskDetail>>(`/api/batch-task/${id}/result`)
}