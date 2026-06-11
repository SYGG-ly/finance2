<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const menus = computed(() => authStore.menus.filter((item) => item.visible === 1))

function handleSelect(path: string) {
  router.push(path)
}

function handleLogout() {
  authStore.logout()
  router.replace('/login')
}
</script>

<template>
  <div class="layout-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">AI</div>
        <div>
          <strong>财务中后台</strong>
          <p>权限与账务管理</p>
        </div>
      </div>
      <el-menu
        :default-active="route.path"
        class="menu"
        @select="handleSelect"
      >
        <el-menu-item
          v-for="item in menus"
          :key="item.id"
          :index="item.routePath || '/dashboard'"
        >
          <span>{{ item.menuName }}</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <section class="main-area">
      <header class="topbar page-card">
        <div>
          <h2>{{ authStore.user?.roleName || '系统用户' }}</h2>
          <p>欢迎回来，{{ authStore.user?.realName || authStore.user?.username }}</p>
        </div>
        <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
      </header>
      <main class="content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<style scoped>
.layout-shell {
  display: grid;
  grid-template-columns: 250px 1fr;
  min-height: 100vh;
  gap: 20px;
  padding: 20px;
}

.sidebar {
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 100%);
  color: #e2e8f0;
  border-radius: 24px;
  padding: 18px;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.24);
}

.brand {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 10px 24px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, #f97316, #0ea5e9);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.brand p {
  margin: 4px 0 0;
  color: #94a3b8;
  font-size: 12px;
}

.menu {
  border-right: none;
  background: transparent;
}

.menu :deep(.el-menu-item) {
  color: #cbd5e1;
  border-radius: 12px;
  margin-bottom: 8px;
}

.menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: rgba(14, 165, 233, 0.22);
}

.main-area {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: calc(100vh - 40px);
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 22px 28px;
}

.topbar h2 {
  margin: 0;
  font-size: 20px;
}

.topbar p {
  margin: 6px 0 0;
  color: #64748b;
}

.content {
  flex: 1 1 auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
</style>
