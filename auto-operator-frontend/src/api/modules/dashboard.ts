import { http } from '@/api/http'
import type { ApiResponse } from '@/types/api'

// 驾驶舱统计数据响应类型
export interface DashboardStatsResponse {
  totalServers: number
  onlineServers: number
  warningServers: number
  offlineServers: number
  totalTrend: number
  onlineTrend: number
  warningTrend: number
  offlineTrend: number
}

// 服务器状态分布响应类型
export interface ServerStatusDistributionResponse {
  items: Array<{
    name: string
    value: number
    color: string
  }>
}

// 资源使用率响应类型
export interface ResourceUsageResponse {
  items: Array<{
    name: string
    usage: number
  }>
}

// 服务器地理分布响应类型
export interface ServerGeoDistributionResponse {
  items: Array<{
    name: string
    value: number
    coordinate: {
      lat: number
      lng: number
    }
  }>
}

// 告警列表响应类型
export interface AlertListResponse {
  items: Array<{
    id: number
    title: string
    serverName: string
    level: string
    time: string
    description: string
  }>
}

/**
 * 获取驾驶舱统计数据
 */
export const getDashboardStats = () => {
  return http.get<ApiResponse<DashboardStatsResponse>>('/api/v1/dashboard/stats')
}

/**
 * 获取服务器状态分布
 */
export const getServerStatusDistribution = () => {
  return http.get<ApiResponse<ServerStatusDistributionResponse>>('/api/v1/dashboard/server-status-distribution')
}

/**
 * 获取资源使用率
 */
export const getResourceUsage = () => {
  return http.get<ApiResponse<ResourceUsageResponse>>('/api/v1/dashboard/resource-usage')
}

/**
 * 获取服务器地理分布
 */
export const getServerGeoDistribution = () => {
  return http.get<ApiResponse<ServerGeoDistributionResponse>>('/api/v1/dashboard/server-geo-distribution')
}

/**
 * 获取最新告警列表
 */
export const getLatestAlerts = () => {
  return http.get<ApiResponse<AlertListResponse>>('/api/v1/dashboard/latest-alerts')
}