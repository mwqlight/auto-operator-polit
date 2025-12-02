<template>
  <q-layout view="hHh lpR fFf" class="cyber-layout">
    <!-- 头部导航 -->
    <q-header elevated class="cyber-header">
      <q-toolbar>
        <q-btn
          flat
          dense
          round
          icon="menu"
          aria-label="Menu"
          @click="toggleLeftDrawer"
          class="text-secondary"
        />

        <q-toolbar-title class="cyber-title">
          智能运维驾驶舱
        </q-toolbar-title>

        <div class="header-actions">
          <q-btn
            flat
            round
            icon="notifications"
            class="text-secondary q-mr-sm"
          >
            <q-badge color="negative" floating>3</q-badge>
          </q-btn>
          
          <q-btn flat round class="text-secondary">
            <q-avatar size="26px">
              <img src="https://cdn.quasar.dev/img/boy-avatar.png" />
            </q-avatar>
            <q-menu>
              <q-list style="min-width: 150px">
                <q-item clickable v-close-popup>
                  <q-item-section>个人中心</q-item-section>
                </q-item>
                <q-item clickable v-close-popup>
                  <q-item-section>设置</q-item-section>
                </q-item>
                <q-separator />
                <q-item clickable v-close-popup @click="handleLogout">
                  <q-item-section>退出登录</q-item-section>
                </q-item>
              </q-list>
            </q-menu>
          </q-btn>
        </div>
      </q-toolbar>
    </q-header>

    <!-- 左侧导航栏 -->
    <q-drawer
      v-model="leftDrawerOpen"
      show-if-above
      bordered
      class="cyber-drawer"
    >
      <div class="drawer-header">
        <div class="logo-container">
          <q-icon name="settings_ethernet" size="lg" color="secondary" />
          <span class="logo-text">AutoOps</span>
        </div>
      </div>

      <q-list class="menu-list">
        <q-item
          v-for="route in menuRoutes"
          :key="route.path"
          :to="route.path"
          clickable
          v-ripple
          :class="{ 'active-item': $route.path === route.path }"
        >
          <q-item-section avatar>
            <q-icon :name="route.meta?.icon" :color="$route.path === route.path ? 'secondary' : 'white'" />
          </q-item-section>
          <q-item-section :class="{ 'text-secondary': $route.path === route.path }">
            {{ route.meta?.title }}
          </q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <!-- 主内容区域 -->
    <q-page-container class="cyber-page-container">
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { routes } from '@/router'

const router = useRouter()
const leftDrawerOpen = ref(true)

// 获取菜单路由
const menuRoutes = computed(() => {
  return routes[0].children?.filter(route => 
    route.meta?.title && 
    !route.meta?.hideInMenu && 
    route.path !== '/login' && 
    route.path !== '/:pathMatch(.*)*'
  ) || []
})

const toggleLeftDrawer = () => {
  leftDrawerOpen.value = !leftDrawerOpen.value
}

const handleLogout = () => {
  // 清除用户信息
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.cyber-layout {
  background-color: #0a0e2a;
  color: #ffffff;
}

.cyber-header {
  background-color: rgba(10, 14, 42, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 243, 255, 0.2);
}

.cyber-title {
  font-weight: 700;
  background: linear-gradient(135deg, #0a0e2a 0%, #00f3ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.header-actions {
  display: flex;
  align-items: center;
}

.cyber-drawer {
  background-color: rgba(10, 14, 42, 0.8);
  backdrop-filter: blur(10px);
  border-right: 1px solid rgba(0, 243, 255, 0.2);
}

.drawer-header {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 243, 255, 0.1);
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: #00f3ff;
}

.menu-list {
  padding: 10px 0;
}

.q-item {
  margin: 5px 10px;
  border-radius: 8px;
  transition: all 0.3s ease;
  
  &:hover {
    background-color: rgba(0, 243, 255, 0.1);
  }
}

.active-item {
  background-color: rgba(0, 243, 255, 0.2);
  border-left: 3px solid #00f3ff;
}

.cyber-page-container {
  background-color: #0a0e2a;
}
</style>