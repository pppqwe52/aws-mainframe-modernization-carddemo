import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/useAuthStore'
import { preloadNextLikelyRoutes } from '@/utils/preload'
import AppLayout from '@/layouts/AppLayout.vue'

/**
 * Vue Router Configuration
 * 
 * Defines routes with lazy loading, authentication guards, and page titles
 * Requirements: 10.5, 6.3 (code splitting and lazy loading)
 */

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  // Public routes (no layout)
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { 
      requiresAuth: false,
      title: '登入 - CardDemo'
    }
  },
  // Protected routes (with AppLayout)
  {
    path: '/',
    component: AppLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { 
          requiresAuth: true,
          title: '儀表板 - CardDemo'
        }
      },
      {
        path: 'accounts',
        name: 'AccountList',
        component: () => import('@/views/AccountListView.vue'),
        meta: { 
          requiresAuth: true,
          title: '帳戶管理 - CardDemo'
        }
      },
      {
        path: 'accounts/create',
        name: 'AccountCreate',
        component: () => import('@/views/AccountCreateView.vue'),
        meta: { 
          requiresAuth: true,
          title: '新增帳戶 - CardDemo'
        }
      },
      {
        path: 'accounts/:id',
        name: 'AccountDetail',
        component: () => import('@/views/AccountDetailView.vue'),
        meta: { 
          requiresAuth: true,
          title: '帳戶詳情 - CardDemo'
        }
      },
      {
        path: 'accounts/:id/edit',
        name: 'AccountEdit',
        component: () => import('@/views/AccountEditView.vue'),
        meta: { 
          requiresAuth: true,
          title: '編輯帳戶 - CardDemo'
        }
      },
      {
        path: 'transactions',
        name: 'TransactionList',
        component: () => import('@/views/TransactionListView.vue'),
        meta: { 
          requiresAuth: true,
          title: '交易記錄 - CardDemo'
        }
      },
      {
        path: 'transactions/create',
        name: 'TransactionCreate',
        component: () => import('@/views/TransactionCreateView.vue'),
        meta: { 
          requiresAuth: true,
          title: '新增交易 - CardDemo'
        }
      },
      {
        path: 'transactions/:id',
        name: 'TransactionDetail',
        component: () => import('@/views/TransactionDetailView.vue'),
        meta: { 
          requiresAuth: true,
          title: '交易詳情 - CardDemo'
        }
      },
      {
        path: 'cards',
        name: 'CardManagement',
        component: () => import('@/views/CardManagementView.vue'),
        meta: { 
          requiresAuth: true,
          title: '信用卡管理 - CardDemo'
        }
      },
      {
        path: 'admin',
        name: 'SystemAdmin',
        component: () => import('@/views/SystemAdminView.vue'),
        meta: { 
          requiresAuth: true,
          requiresAdmin: true,
          title: '系統管理 - CardDemo'
        }
      }
    ]
  },
  // 404 Not Found
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFoundView.vue'),
    meta: {
      requiresAuth: false,
      title: '頁面不存在 - CardDemo'
    }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

/**
 * Navigation guard for authentication
 * Checks if route requires authentication and redirects accordingly
 */
router.beforeEach(async (to, _from, next) => {
  const authStore = useAuthStore()
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  
  // Set page title
  if (to.meta.title) {
    document.title = to.meta.title as string
  }
  
  // Check authentication
  if (requiresAuth && !authStore.isAuthenticated) {
    // Try to fetch current user if token exists
    try {
      await authStore.fetchCurrentUser()
      next()
    } catch (error) {
      // Redirect to login if not authenticated
      next({ 
        name: 'Login', 
        query: { redirect: to.fullPath } 
      })
    }
  } else if (to.name === 'Login' && authStore.isAuthenticated) {
    // Redirect to dashboard if already authenticated
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

/**
 * After navigation hook for scroll behavior and intelligent prefetching
 */
router.afterEach((to) => {
  // Scroll to top after navigation
  window.scrollTo(0, 0)
  
  // Preload likely next routes for better perceived performance
  preloadNextLikelyRoutes(to, router)
})

export default router
