// 服务器相关类型定义
export interface Server {
  id: number
  name: string
  hostname: string
  ip: string
  os: string
  osVersion: string
  status: 'online' | 'offline' | 'maintenance'
  type: 'physical' | 'virtual' | 'cloud' | 'container'
  location: string
  tags: string[]
  cpu: {
    cores: number
    model: string
    usage: number
  }
  memory: {
    total: number
    used: number
    usage: number
  }
  storage: {
    total: number
    used: number
    usage: number
  }
  network: {
    inbound: number
    outbound: number
  }
  createdAt: string
  updatedAt: string
}

export interface ServerGroup {
  id: number
  name: string
  description: string
  servers: number[]
  tags: string[]
  createdAt: string
  updatedAt: string
}

export interface ServerFilter {
  search?: string
  status?: string
  type?: string
  location?: string
  tags?: string[]
  page: number
  pageSize: number
}

export interface ServerResponse {
  items: Server[]
  total: number
  page: number
  pageSize: number
}