import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../store/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/login/LoginView.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/dashboard/DashboardView.vue'),
      },
      {
        path: 'users',
        name: 'users',
        component: () => import('../views/users/UserView.vue'),
      },
      {
        path: 'roles',
        name: 'roles',
        component: () => import('../views/roles/RoleView.vue'),
      },
      {
        path: 'menus',
        name: 'menus',
        component: () => import('../views/menus/MenuView.vue'),
      },
      {
        path: 'categories',
        name: 'categories',
        component: () => import('../views/categories/CategoryView.vue'),
      },
      {
        path: 'records',
        name: 'records',
        component: () => import('../views/records/RecordView.vue'),
      },
      {
        path: 'logs',
        name: 'logs',
        component: () => import('../views/logs/OperationLogView.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  if (to.meta.public) {
    if (authStore.isLogin && to.path === '/login') {
      return '/'
    }
    return true
  }

  if (!authStore.isLogin) {
    return '/login'
  }

  if (!authStore.user) {
    try {
      await authStore.fetchCurrentUser()
    } catch {
      authStore.logout()
      return '/login'
    }
  }

  return true
})

export default router
