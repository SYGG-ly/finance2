import { defineStore } from 'pinia'
import type { LoginUser } from '../types'
import { getCurrentUser, login } from '../api/auth'
import { getToken, getUser, removeToken, removeUser, setToken, setUser } from '../utils/storage'

const AUDIT_SESSION_KEY = 'dashboard_ai_audit_streamed_v2'

function collectPermissions(menus: LoginUser['menus'], permissions: Set<string>) {
  for (const menu of menus) {
    if (menu.permissionCode) {
      permissions.add(menu.permissionCode)
    }
    if (menu.children?.length) {
      collectPermissions(menu.children, permissions)
    }
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: getToken(),
    user: getUser() as LoginUser | null,
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    menus: (state) => state.user?.menus || [],
    permissions: (state) => {
      const permissions = new Set<string>()
      if (state.user?.menus?.length) {
        collectPermissions(state.user.menus, permissions)
      }
      return permissions
    },
  },
  actions: {
    async loginAction(payload: { username: string; password: string }) {
      const data = await login(payload)
      this.token = data.token || ''
      this.user = data
      sessionStorage.removeItem(AUDIT_SESSION_KEY)
      setToken(this.token)
      setUser(data)
      return data
    },
    async fetchCurrentUser() {
      const data = await getCurrentUser()
      this.user = {
        ...this.user,
        ...data,
        token: this.token,
      } as LoginUser
      setUser(this.user)
      return data
    },
    logout() {
      this.token = ''
      this.user = null
      sessionStorage.removeItem(AUDIT_SESSION_KEY)
      removeToken()
      removeUser()
    },
    hasPermission(permissionCode: string) {
      return this.permissions.has('*:*') || this.permissions.has(permissionCode)
    },
  },
})
