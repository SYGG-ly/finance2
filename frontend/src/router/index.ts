import { createRouter, createWebHistory } from "vue-router"
import { useAuthStore } from "../store/auth"

const routes = [
  {
    path: "/login",
    name: "login",
    component: () => import("../views/login/LoginView.vue"),
    meta: { public: true },
  },
  {
    path: "/",
    component: () => import("../layouts/MainLayout.vue"),
    redirect: "/dashboard",
    children: [
      {
        path: "dashboard",
        name: "dashboard",
        component: () => import("../views/dashboard/DashboardView.vue"),
        meta: { permission: "dashboard:view" },
      },
      {
        path: "users",
        name: "users",
        component: () => import("../views/users/UserView.vue"),
        meta: { permission: "user:view" },
      },
      {
        path: "roles",
        name: "roles",
        component: () => import("../views/roles/RoleView.vue"),
        meta: { permission: "role:view" },
      },
      {
        path: "menus",
        name: "menus",
        component: () => import("../views/menus/MenuView.vue"),
        meta: { permission: "menu:view" },
      },
      {
        path: "categories",
        name: "categories",
        component: () => import("../views/categories/CategoryView.vue"),
        meta: { permission: "category:view" },
      },
      {
        path: "records",
        name: "records",
        component: () => import("../views/records/RecordView.vue"),
        meta: { permission: "record:view" },
      },
      {
        path: "bank-cards",
        name: "bank-cards",
        component: () => import("../views/bank-cards/BankCardView.vue"),
        meta: { permission: "bank-card:view" },
      },
      {
        path: "bank-cards/logs",
        name: "bank-card-logs",
        component: () => import("../views/bank-cards/BankCardOperationLogView.vue"),
        meta: { permission: "bank-card:view" },
      },
      {
        path: "logs",
        name: "logs",
        component: () => import("../views/logs/OperationLogView.vue"),
        meta: { permission: "log:view" },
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
    if (authStore.isLogin && to.path === "/login") {
      return "/"
    }
    return true
  }

  if (!authStore.isLogin) {
    return "/login"
  }

  if (!authStore.user) {
    try {
      await authStore.fetchCurrentUser()
    } catch {
      authStore.logout()
      return "/login"
    }
  }

  const permission = to.meta.permission as string | undefined
  if (permission && !authStore.hasPermission(permission)) {
    return authStore.menus[0]?.routePath || "/dashboard"
  }

  return true
})

export default router
