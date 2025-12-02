<template>
  <div class="login-container">
    <div class="login-card glass-card">
      <div class="login-header">
        <h1 class="login-title">智能运维驾驶舱</h1>
        <p class="login-subtitle">全方位服务器生命周期管理平台</p>
      </div>
      
      <q-form @submit="handleLogin" class="login-form">
        <q-input
          v-model="loginForm.username"
          label="用户名"
          outlined
          dark
          color="secondary"
          class="q-mb-md"
          :rules="[val => !!val || '请输入用户名']"
        >
          <template v-slot:prepend>
            <q-icon name="person" />
          </template>
        </q-input>
        
        <q-input
          v-model="loginForm.password"
          label="密码"
          outlined
          dark
          color="secondary"
          type="password"
          class="q-mb-lg"
          :rules="[val => !!val || '请输入密码']"
        >
          <template v-slot:prepend>
            <q-icon name="lock" />
          </template>
        </q-input>
        
        <div class="login-actions">
          <q-checkbox
            v-model="rememberMe"
            label="记住我"
            dark
            color="secondary"
            class="q-mr-md"
          />
          <q-btn
            flat
            color="secondary"
            label="忘记密码?"
            class="forget-password"
          />
        </div>
        
        <q-btn
          type="submit"
          label="登录"
          color="secondary"
          class="full-width cyber-button q-mt-lg"
          :loading="loading"
          size="md"
        />
      </q-form>
      
      <div class="login-footer">
        <p>© 2023 智能运维驾驶舱. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useUserStore } from '@/store/user'
import { login } from '@/api/modules/auth'
import type { LoginForm } from '@/types/user'

const router = useRouter()
const $q = useQuasar()
const userStore = useUserStore()

const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive<LoginForm>({
  username: '',
  password: ''
})

const handleLogin = async () => {
  loading.value = true
  
  try {
    const response = await login(loginForm)
    
    if (response.code === 200) {
      const { token, user } = response.data
      
      // 保存用户信息
      userStore.setToken(token)
      userStore.setUser(user)
      userStore.setPermissions(user.permissions)
      
      $q.notify({
        type: 'positive',
        message: '登录成功',
        position: 'top'
      })
      
      // 跳转到首页
      router.push('/dashboard')
    }
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #0a0e2a 0%, #00334a 100%);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-image: url('@/assets/cyber-grid.svg');
    opacity: 0.1;
    z-index: 0;
  }
}

.login-card {
  width: 400px;
  max-width: 90%;
  padding: 40px;
  z-index: 1;
  position: relative;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #0a0e2a 0%, #00f3ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.login-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.login-form {
  margin-bottom: 20px;
}

.login-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.forget-password {
  font-size: 12px;
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  
  p {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
  }
}
</style>