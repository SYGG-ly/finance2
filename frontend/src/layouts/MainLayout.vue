<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { Tickets, UserFilled } from '@element-plus/icons-vue'
import * as ElIcons from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const sentinelRef = ref<HTMLElement | null>(null)
const isStuck = ref(false)
let observer: IntersectionObserver | null = null

const menus = computed(() =>
  authStore.menus.filter((item) => item.visible === 1),
)

const coreMenus = computed(() => {
  const coreRoutes = ['/dashboard', '/categories', '/records', '/bank-cards', '/bank-cards/logs']
  return menus.value.filter((m) => coreRoutes.includes(m.routePath || ''))
})

const systemMenus = computed(() => {
  const sysRoutes = ['/users', '/roles', '/menus', '/logs']
  return menus.value.filter((m) => sysRoutes.includes(m.routePath || ''))
})

function resolveIcon(name?: string) {
  if (!name) return Tickets
  return (ElIcons as Record<string, any>)[name] || Tickets
}

function handleUserCommand(cmd: string) {
  if (cmd === 'logout') {
    authStore.logout()
    router.replace('/login')
  }
}

onMounted(() => {
  observer = new IntersectionObserver(
    ([entry]) => {
      isStuck.value = !entry.isIntersecting
    },
    { threshold: [0] },
  )
  if (sentinelRef.value) {
    observer.observe(sentinelRef.value)
  }
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<template>
  <div class="layout-shell">
    <!-- IntersectionObserver sentinel: detects when navbar becomes sticky -->
    <div ref="sentinelRef" class="sentinel"></div>

    <nav class="top-navbar" :class="{ 'is-stuck': isStuck }">
      <!-- Brand -->
      <div class="navbar-brand">
        <div class="brand-mark">
          <el-icon :size="18"><component :is="resolveIcon('Odometer')" /></el-icon>
        </div>
        <span class="brand-text">财务后台</span>
      </div>

      <!-- Inline Menu Items -->
      <div class="navbar-menus">
        <template v-for="item in coreMenus" :key="item.id">
          <div
            class="nav-item"
            :class="{ 'is-active': route.path === item.routePath }"
            @click="router.push(item.routePath || '/dashboard')"
          >
            <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
            <span>{{ item.menuName }}</span>
          </div>
        </template>

        <div v-if="coreMenus.length && systemMenus.length" class="nav-group-divider"></div>

        <template v-for="item in systemMenus" :key="item.id">
          <div
            class="nav-item"
            :class="{ 'is-active': route.path === item.routePath }"
            @click="router.push(item.routePath || '/dashboard')"
          >
            <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
            <span>{{ item.menuName }}</span>
          </div>
        </template>
      </div>

      <!-- User -->
      <div class="navbar-user">
        <el-dropdown
          trigger="hover"
          popper-class="navbar-dropdown-popper"
          @command="handleUserCommand"
        >
          <span class="user-trigger">
            <el-icon :size="20"><UserFilled /></el-icon>
            <span class="user-name">{{ authStore.user?.realName || authStore.user?.username }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="settings">个人设置</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </nav>

    <section class="main-area">
      <main class="content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<style scoped>
.layout-shell {
  min-height: 100vh;
}

/* ===== Top Navbar ===== */

.top-navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.85);
  transition: background 300ms ease, box-shadow 300ms ease, border-color 300ms ease,
    margin 300ms ease, border-radius 300ms ease, width 300ms ease;
}

/* Stuck state: floating rounded card */
.top-navbar.is-stuck {
  margin: 8px 16px;
  width: calc(100% - 32px);
  border-radius: 16px;
}

/* ===== Sentinel for IntersectionObserver ===== */

.sentinel {
  width: 1px;
  height: 1px;
  pointer-events: none;
  overflow: hidden;
}

/* ===== Brand ===== */

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.brand-mark {
  width: 32px;
  height: 32px;
  min-width: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0D9488, #D97706);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  transition: transform 200ms ease-out;
  cursor: default;
}

.brand-mark:hover {
  transform: scale(1.05);
}

.brand-text {
  font-size: 16px;
  font-weight: 700;
  color: #134E4A;
  white-space: nowrap;
}

/* ===== Inline Menu Items ===== */

.navbar-menus {
  display: flex;
  align-items: center;
  gap: 2px;
  flex: 1;
  justify-content: center;
  overflow-x: auto;
  padding: 0 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: #374151;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  transition: background 200ms ease-out, color 200ms ease-out;
}

.nav-item:hover {
  background: #CCFBF1;
  color: #0D9488;
}

.nav-item.is-active {
  background: #0D9488;
  color: #FFFFFF;
}

.nav-item.is-active:hover {
  background: #0D9488;
  color: #FFFFFF;
}

.nav-group-divider {
  width: 1px;
  height: 24px;
  background: #E2E8F0;
  margin: 0 6px;
  flex-shrink: 0;
}

/* ===== User Area ===== */

.navbar-user {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  height: 36px;
  border-radius: 8px;
  color: #374151;
  font-size: 14px;
  cursor: pointer;
  transition: box-shadow 200ms ease-out;
}

.user-trigger:hover {
  box-shadow: inset 0 0 0 1px #0D9488;
}

.user-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== Main Content Area ===== */

.main-area {
  margin-left: 0;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: calc(100vh - 64px);
}

.content {
  flex: 1 1 auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
}


</style>