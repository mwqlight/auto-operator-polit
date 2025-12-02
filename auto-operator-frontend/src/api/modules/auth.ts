import request from '@/utils/request'
import type { LoginForm, LoginResponse, User } from '@/types/user'

// 登录
export function login(data: LoginForm) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  }) as Promise<{ code: number; data: LoginResponse; message: string }>
}

// 登出
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/auth/user',
    method: 'get'
  }) as Promise<{ code: number; data: User; message: string }>
}