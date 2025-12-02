import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))
  const permissions = ref<string[]>([])
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const hasPermission = computed(() => (permission: string) => {
    return permissions.value.includes(permission)
  })
  
  // 方法
  function setUser(userData: User) {
    user.value = userData
  }
  
  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  function setPermissions(newPermissions: string[]) {
    permissions.value = newPermissions
  }
  
  function logout() {
    user.value = null
    token.value = null
    permissions.value = []
    localStorage.removeItem('token')
  }
  
  return {
    // 状态
    user,
    token,
    permissions,
    
    // 计算属性
    isLoggedIn,
    hasPermission,
    
    // 方法
    setUser,
    setToken,
    setPermissions,
    logout
  }
})