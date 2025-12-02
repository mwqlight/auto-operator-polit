import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import MainLayout from '@/components/layout/MainLayout.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard',
    component: MainLayout,
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: {
          title: '运维驾驶舱',
          icon: 'dashboard',
          requiresAuth: true
        }
      },
      {
        path: 'servers',
        name: 'Servers',
        component: () => import('@/views/server/index.vue'),
        meta: {
          title: '服务器管理',
          icon: 'computer',
          requiresAuth: true
        }
      },
      {
        path: 'scripts',
        name: 'Scripts',
        component: () => import('@/views/scripts/index.vue'),
        meta: {
          title: '脚本管理',
          icon: 'code',
          requiresAuth: true
        }
      },
      {
        path: 'ai-assistant',
        name: 'AIAssistant',
        component: () => import('@/views/ai-assistant/index.vue'),
        meta: {
          title: 'AI运维助手',
          icon: 'smart_toy',
          requiresAuth: true
        }
      },
      {
        path: 'monitoring',
        name: 'Monitoring',
        component: () => import('@/views/monitoring/index.vue'),
        meta: {
          title: '监控预警',
          icon: 'monitor_heart',
          requiresAuth: true
        }
      },
      {
        path: 'security',
        name: 'Security',
        component: () => import('@/views/security/index.vue'),
        meta: {
          title: '安全加固',
          icon: 'security',
          requiresAuth: true
        }
      },
      {
        path: 'storage',
        name: 'Storage',
        component: () => import('@/views/storage/index.vue'),
        meta: {
          title: '存储管理',
          icon: 'storage',
          requiresAuth: true
        }
      },
      {
        path: 'deployment',
        name: 'Deployment',
        component: () => import('@/views/deployment/index.vue'),
        meta: {
          title: '系统部署',
          icon: 'deployed_code',
          requiresAuth: true
        }
      },
      {
        path: 'batch-task',
        name: 'BatchTask',
        component: () => import('@/views/batchTask/index.vue'),
        meta: {
          title: '批量任务',
          icon: 'task',
          requiresAuth: true
        }
      },
      {
        path: 'server-init-task',
        name: 'ServerInitTask',
        component: () => import('@/views/serverInitTask/index.vue'),
        meta: {
          title: '服务器初始化',
          icon: 'settings_suggest',
          requiresAuth: true
        }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
      hideInMenu: true
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false,
      hideInMenu: true
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta?.title) {
    document.title = `${to.meta.title} - 智能运维驾驶舱`
  }
  
  // 检查是否需要认证
  const isAuthenticated = localStorage.getItem('token')
  
  if (to.meta?.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if (to.path === '/login' && isAuthenticated) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
export { routes}