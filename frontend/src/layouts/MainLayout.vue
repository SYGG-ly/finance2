<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const menus = computed(() => authStore.menus.filter((item) => item.visible === 1))
const navMenuRef = ref<HTMLElement>()
const indicatorTop = ref(0)

function handleSelect(path: string) {
  router.push(path)
}

function handleLogout() {
  authStore.logout()
  router.replace('/login')
}

function firstVisibleChild(item: { routePath?: string; children?: Array<{ routePath?: string; visible: number }> }) {
  const child = item.children?.find((menu) => menu.visible === 1 && menu.routePath)
  return child?.routePath || item.routePath || '/dashboard'
}

async function updateIndicatorTop() {
  await nextTick()
  const container = navMenuRef.value
  const activeItem = container?.querySelector<HTMLElement>('.el-menu-item.is-active')
  if (!container || !activeItem) {
    indicatorTop.value = 0
    return
  }

  const containerRect = container.getBoundingClientRect()
  const activeRect = activeItem.getBoundingClientRect()
  indicatorTop.value = activeRect.top - containerRect.top + container.scrollTop + activeRect.height / 2 - 9
}

watch([() => route.path, menus], updateIndicatorTop, { flush: 'post' })
onMounted(updateIndicatorTop)
</script>

<template>
  <div class="app-shell">
    <!-- Ambient Glows -->
    <div class="ambient-glow g1"></div>
    <div class="ambient-glow g2"></div>
    <div class="ambient-glow g3"></div>

    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">卢</div>
        <div class="brand-text">
          <strong>财务权限系统</strong>
          <p>古蜀青铜 · 今朝财务</p>
        </div>
      </div>
      <nav ref="navMenuRef" class="nav-menu">
        <el-menu
          :default-active="route.path"
          class="menu"
          @select="handleSelect"
        >
          <template v-for="item in menus" :key="item.id">
            <el-sub-menu v-if="item.children?.some((child) => child.visible === 1)" :index="firstVisibleChild(item)">
              <template #title>
                <span>{{ item.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children.filter((menu) => menu.visible === 1)"
                :key="child.id"
                :index="child.routePath || '/dashboard'"
              >
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="item.routePath || '/dashboard'">
              <span>{{ item.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
        <div class="menu-indicator" :style="{ top: indicatorTop + 'px' }"></div>
      </nav>
      <div class="sidebar-footer">古蜀青铜 · 今朝财务</div>
    </aside>

    <section class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <span class="topbar-greeting">欢迎回来</span>
          <h2>{{ authStore.user?.realName || authStore.user?.username }}</h2>
        </div>
        <div class="topbar-right">
          <!-- Bell Icon (inline SVG) -->
          <button class="topbar-btn" title="666">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9"/>
              <path d="M10.3 21a1.94 1.94 0 0 0 3.4 0"/>
            </svg>
            <!-- <span class="topbar-badge">3</span> -->
          </button>
          <!-- Logout -->
          <button class="topbar-btn" title="退出登录" @click="handleLogout">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
          </button>
          <!-- <div class="topbar-avatar">{{ (authStore.user?.realName || authStore.user?.username)?.[0] || 'S' }}</div> -->
        </div>
      </header>
     <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="route-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </section>
  </div>
</template>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background: #08080C;

}

.ambient-glow {
  position: fixed;
  pointer-events: none;
  z-index: 0;
  border-radius: 50%;
  filter: blur(100px);
}
.ambient-glow.g1 {
  width: 500px; height: 500px;
  top: -200px; right: -150px;
  background: radial-gradient(circle, rgba(205,127,50,0.06), transparent 70%);
}
.ambient-glow.g2 {
  width: 400px; height: 400px;
  bottom: -150px; left: -150px;
  background: radial-gradient(circle, rgba(42,157,143,0.05), transparent 70%);
}
.ambient-glow.g3 {
  width: 350px; height: 350px;
  top: 40%; left: 55%;
  background: radial-gradient(circle, rgba(200,169,110,0.03), transparent 70%);
}

.sidebar {
  position: sticky;
  top: 0;
  width: 240px;
  flex-shrink: 0;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(180deg, rgba(10,8,6,0.98) 0%, rgba(8,8,12,0.96) 100%);
  border-right: 1px solid rgba(205,127,50,0.1);
  display: flex;
  flex-direction: column;
  z-index: 10;

}
.sidebar::after {
  content: '';
  position: absolute;
  top: 5%;
  bottom: 5%;
  right: -1px;
  width: 1px;
  background: linear-gradient(180deg, transparent, rgba(205,127,50,0.2), rgba(42,157,143,0.15), transparent);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 20px 18px;
  border-bottom: 1px solid rgba(205,127,50,0.08);
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: linear-gradient(135deg, #CD7F32, #C8A96E);
  color: #08080C;
  display: grid;
  place-items: center;
  font-family: 'Noto Serif SC', serif;
  font-weight: 900;
  font-size: 18px;
  box-shadow: 0 0 12px rgba(205,127,50,0.25);
  flex-shrink: 0;
}

.brand-text strong {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-weight: 700;
  font-size: 15px;
  color: #D4A574;
  letter-spacing: 2px;
}

.brand-text p {
  margin: 3px 0 0;
  font-size: 11px;
  color: #6A5E4E;
  letter-spacing: 1px;
}

.nav-menu {
  position: relative;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 10px 0;
}

.nav-menu::-webkit-scrollbar {
  width: 0;
}


.menu-indicator {
  position: absolute;
  left: 0;
  top: 0;
  width: 3px;
  height: 18px;
  border-radius: 0 2px 2px 0;
  background: linear-gradient(180deg, #CD7F32, #C8A96E);
  transition: top 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  pointer-events: none;
  z-index: 1;
}

.menu {
  border-right: none;
  background: transparent;
  position: relative;
}

.menu :deep(.el-menu-item) {
  color: #A89880;
  border-radius: 6px;
  margin: 2px 10px;

  height: 42px;
  line-height: 42px;
  font-size: 15px;
  transition: all 0.2s;
}

.menu :deep(.el-menu-item:hover) {
  color: #D4A574;
  background: rgba(205,127,50,0.06);
}

.menu :deep(.el-menu-item.is-active) {
  color: #D4A574;
  font-weight: 500;
  background: linear-gradient(90deg, rgba(205,127,50,0.12), rgba(205,127,50,0.03));

}



.menu :deep(.el-sub-menu) {
  border-radius: 6px;
  margin: 2px 10px;
}

.menu :deep(.el-sub-menu__title) {
  color: #A89880;
  border-radius: 6px;

  height: 42px;
  line-height: 42px;
  font-size: 15px;
  transition: all 0.2s;
}

.menu :deep(.el-sub-menu__title:hover) {
  color: #D4A574;
  background: rgba(205,127,50,0.06);
}

.menu :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: #D4A574;
  font-weight: 500;
}

.menu :deep(.el-sub-menu .el-menu) {
  background: transparent;
  position: relative;
}

.menu :deep(.el-sub-menu .el-menu-item) {
  min-width: 0;
  height: 40px;
  line-height: 40px;
  margin: 1px 10px 1px 24px;
  padding-left: 18px !important;
  color: #A89880;
  background: transparent;
  position: relative;
  border-radius: 6px;
  font-size: 14px;
}

.menu :deep(.el-sub-menu .el-menu-item.is-active) {
  color: #D4A574;
  background: rgba(205,127,50,0.08);
}



.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(205,127,50,0.06);
  font-size: 11px;
  color: #5A4E3E;
  text-align: center;
  font-family: 'Noto Serif SC', serif;
  letter-spacing: 2px;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
 min-width: 0;

  background: #08080C;

  z-index: 1;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 28px;
  height: 62px;
  background: linear-gradient(180deg, rgba(10,8,6,0.96), rgba(8,8,12,0.92));
  border-bottom: 1px solid rgba(205,127,50,0.08);

  z-index: 5;
  flex-shrink: 0;
}

.topbar::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 8%;
  right: 8%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(205,127,50,0.2), rgba(42,157,143,0.15), transparent);
}

.topbar-left {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.topbar-greeting {
  font-size: 12px;
  color: #6A5E4E;
}

.topbar h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #D4A574;
  font-family: 'Noto Serif SC', serif;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.topbar-btn {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  border: 1px solid rgba(205,127,50,0.1);
  background: rgba(205,127,50,0.04);
  color: #8A7E6E;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;

}

.topbar-btn:hover {
  border-color: rgba(205,127,50,0.25);
  background: rgba(205,127,50,0.08);
  color: #D4A574;
}

.topbar-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 15px;
  height: 15px;
  background: #C0392B;
  border-radius: 50%;
  font-size: 9px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.topbar-avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid rgba(205,127,50,0.25);
  background: linear-gradient(135deg, #CD7F32, #8B6914);
  color: #08080C;
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 700;
  font-family: 'Noto Serif SC', serif;
}

.content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 20px 28px 28px;
  background: #08080C;
  z-index: 1;
}

.content::-webkit-scrollbar {
  width: 4px;
}
.content::-webkit-scrollbar-track {
  background: transparent;
  position: relative;
}
.content::-webkit-scrollbar-thumb {
  background: rgba(205,127,50,0.2);
  border-radius: 2px;
}
.content::-webkit-scrollbar-thumb:hover {
 background: rgba(205,127,50,0.35);
}
/* route transition */
.route-fade-leave-active,
.route-fade-enter-active {
  transition: opacity 0.35s ease-out, transform 0.35s ease-out;
}
.route-fade-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.route-fade-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>


