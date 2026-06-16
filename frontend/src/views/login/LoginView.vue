<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance } from 'element-plus'
import { useAuthStore } from '../../store/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  username: 'admin',
  password: '123456',
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function submit() {
  if (!formRef.value) {
    return
  }
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }
    loading.value = true
    try {
      await authStore.loginAction(form)
      ElMessage.success('登录成功')
      router.replace('/')
    } finally {
      loading.value = false
    }
  })
}
</script>

<template>
  <div class="login-shell">
    <video class="bg-video" autoplay muted loop playsinline>
      <source src="/login-bg.mp4" type="video/mp4" />
    </video>
    <div class="video-mask"></div>
    <div class="scanline"></div>

    <section class="login-intro" aria-label="系统介绍">
      <span class="eyebrow">
        <span class="eyebrow-mark"></span>
        Finance Control Console
      </span>

      <h1 class="hero-title" aria-label="后台权限管理与财务收支记账系统">
        <span class="title-line" data-text="后台权限管理">后台权限管理</span>
        <span class="title-line title-line-sub" data-text="财务收支记账系统">财务收支记账系统</span>
      </h1>

      <p class="hero-copy">
        统一接入登录认证、角色权限、菜单控制、财务记录与统计分析，
        以沉浸式可视化入口承接系统核心操作。
      </p>

      <div class="tags" aria-label="系统能力">
        <span>JWT 登录认证</span>
        <span>RBAC 权限控制</span>
        <span>财务数据分析</span>
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-glow"></div>
      <div class="panel-head">
        <p class="panel-kicker">Secure Sign In</p>
        <h2>进入系统控制台</h2>
        <p class="panel-desc">默认账号：admin / 123456</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
            size="large"
          />
        </el-form-item>
        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
          登录系统
        </el-button>
      </el-form>
    </section>
  </div>
</template>

<style scoped>
.login-shell {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 760px) minmax(420px, 520px);
  align-items: center;
  justify-content: center;
  gap: 42px;
  padding: 48px 56px;
  isolation: isolate;
  font-family: 'Noto Sans SC', 'Microsoft YaHei', sans-serif;
}

.bg-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: -4;
}

.video-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(104deg, rgba(2, 6, 11, 0.9) 0%, rgba(8, 15, 22, 0.66) 48%, rgba(4, 8, 12, 0.82) 100%),
    radial-gradient(circle at 18% 24%, rgba(130, 206, 202, 0.16), transparent 30%),
    radial-gradient(circle at 76% 26%, rgba(219, 188, 133, 0.12), transparent 24%),
    linear-gradient(180deg, rgba(0, 0, 0, 0.12), rgba(0, 0, 0, 0.4));
  z-index: -3;
}

.scanline {
  position: absolute;
  inset: 0;
  background:
    repeating-linear-gradient(
      180deg,
      rgba(255, 255, 255, 0.025) 0,
      rgba(255, 255, 255, 0.025) 1px,
      transparent 1px,
      transparent 5px
    );
  mix-blend-mode: soft-light;
  opacity: 0.45;
  pointer-events: none;
  z-index: -2;
}

.login-intro {
  color: #f8fafc;
  justify-self: end;
  max-width: 760px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  border: 1px solid rgba(191, 219, 217, 0.34);
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(8, 15, 20, 0.54), rgba(22, 28, 31, 0.28));
  backdrop-filter: blur(12px);
  color: #d5e4e2;
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.12),
    0 12px 28px rgba(0, 0, 0, 0.24);
  animation: introRise 780ms ease-out both;
}

.eyebrow-mark {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: #bfe7e1;
  box-shadow:
    0 0 14px rgba(191, 231, 225, 0.9),
    0 0 28px rgba(219, 188, 133, 0.42);
}

.hero-title {
  position: relative;
  margin: 24px 0 18px;
  font-size: 78px;
  font-weight: 900;
  line-height: 1.02;
  letter-spacing: 0;
  text-transform: none;
}

.title-line {
  position: relative;
  display: block;
  width: fit-content;
  max-width: 100%;
  color: transparent;
  background:
    linear-gradient(100deg, #ffffff 0%, #d8e7e5 25%, #94c9c4 48%, #f2d797 62%, #ffffff 82%),
    linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.9) 48%, transparent 56%);
  background-size: 100% 100%, 230% 100%;
  background-position: 0 0, -130% 0;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-stroke: 1px rgba(255, 255, 255, 0.18);
  filter: drop-shadow(0 18px 28px rgba(0, 0, 0, 0.45));
  animation:
    titleRise 900ms cubic-bezier(0.16, 1, 0.3, 1) both,
    titleShine 5200ms ease-in-out 900ms infinite;
}

.title-line::before,
.title-line::after {
  position: absolute;
  inset: 0;
  content: attr(data-text);
  pointer-events: none;
}

.title-line::before {
  z-index: -1;
  color: rgba(42, 213, 203, 0.22);
  transform: translate(5px, 5px);
  filter: blur(1px);
}

.title-line::after {
  z-index: -2;
  color: rgba(246, 202, 120, 0.2);
  transform: translate(-4px, 8px);
  filter: blur(8px);
}

.title-line-sub {
  margin-top: 6px;
  animation-delay: 120ms, 1100ms;
}

.hero-copy {
  position: relative;
  margin: 0;
  max-width: 700px;
  color: rgba(229, 237, 234, 0.92);
  font-size: 21px;
  font-weight: 500;
  line-height: 1.9;
  text-shadow: 0 8px 22px rgba(0, 0, 0, 0.45);
  animation: introRise 760ms ease-out 240ms both;
}

.hero-copy::before {
  position: absolute;
  left: 0;
  top: -13px;
  width: 112px;
  height: 2px;
  content: '';
  background: linear-gradient(90deg, #f2d797, rgba(148, 201, 196, 0));
  box-shadow: 0 0 18px rgba(242, 215, 151, 0.45);
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 30px;
  animation: introRise 760ms ease-out 360ms both;
}

.tags span {
  position: relative;
  overflow: hidden;
  padding: 10px 15px;
  border: 1px solid rgba(191, 219, 217, 0.26);
  border-radius: 999px;
  background: rgba(9, 16, 22, 0.44);
  color: #e5efed;
  backdrop-filter: blur(10px);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    0 12px 30px rgba(0, 0, 0, 0.2);
}

.tags span::after {
  position: absolute;
  inset: 0;
  content: '';
  background: linear-gradient(110deg, transparent 0%, rgba(255, 255, 255, 0.14) 48%, transparent 60%);
  transform: translateX(-120%);
  animation: chipGlint 4600ms ease-in-out infinite;
}

.tags span:nth-child(2)::after {
  animation-delay: 600ms;
}

.tags span:nth-child(3)::after {
  animation-delay: 1200ms;
}

.login-panel {
  position: relative;
  overflow: hidden;
  justify-self: start;
  width: min(100%, 520px);
  padding: 40px 38px 34px;
  border: 1px solid rgba(191, 219, 217, 0.2);
  border-radius: 28px;
  background: linear-gradient(180deg, rgba(8, 14, 20, 0.74) 0%, rgba(5, 10, 16, 0.86) 100%);
  backdrop-filter: blur(18px);
  box-shadow:
    0 28px 70px rgba(0, 0, 0, 0.48),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.panel-glow {
  position: absolute;
  inset: -38% auto auto 52%;
  width: 280px;
  height: 280px;
  border-radius: 999px;
  background: radial-gradient(circle, rgba(148, 201, 196, 0.32) 0%, rgba(148, 201, 196, 0) 72%);
  pointer-events: none;
}

.panel-head {
  position: relative;
  z-index: 1;
  margin-bottom: 24px;
}

.panel-kicker {
  margin: 0 0 8px;
  color: #bfe7e1;
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.panel-head h2 {
  margin: 0;
  color: #f8fafc;
  font-size: 34px;
  letter-spacing: 0;
}

.panel-desc {
  margin: 10px 0 0;
  color: rgba(218, 229, 226, 0.82);
}

:deep(.el-form-item__label) {
  color: #e2f0ed;
  font-weight: 500;
}

:deep(.el-input__wrapper) {
  min-height: 54px;
  background: rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 0 0 1px rgba(191, 219, 217, 0.18);
}

:deep(.el-input__inner) {
  color: #f8fafc;
}

:deep(.el-input__inner::placeholder) {
  color: rgba(218, 229, 226, 0.52);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow:
    inset 0 0 0 1px rgba(191, 231, 225, 0.72),
    0 0 0 4px rgba(191, 231, 225, 0.08);
}

:deep(.el-input__suffix-inner),
:deep(.el-input__prefix-inner) {
  color: #d5e4e2;
}

.submit-btn {
  width: 100%;
  height: 56px;
  margin-top: 12px;
  border: none;
  border-radius: 16px;
  background: linear-gradient(135deg, #bfe7e1 0%, #8fbdb9 45%, #d6b76e 100%);
  color: #061016;
  font-weight: 700;
  box-shadow: 0 18px 34px rgba(143, 189, 185, 0.26);
}

.submit-btn:hover {
  filter: brightness(1.05);
}

@keyframes titleRise {
  from {
    opacity: 0;
    transform: translateY(26px);
    filter: blur(10px) drop-shadow(0 18px 28px rgba(0, 0, 0, 0.45));
  }

  to {
    opacity: 1;
    transform: translateY(0);
    filter: blur(0) drop-shadow(0 18px 28px rgba(0, 0, 0, 0.45));
  }
}

@keyframes introRise {
  from {
    opacity: 0;
    transform: translateY(18px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes titleShine {
  0%,
  48% {
    background-position: 0 0, -130% 0;
  }

  72%,
  100% {
    background-position: 0 0, 130% 0;
  }
}

@keyframes chipGlint {
  0%,
  56% {
    transform: translateX(-120%);
  }

  78%,
  100% {
    transform: translateX(120%);
  }
}

@media (max-width: 1100px) {
  .login-shell {
    grid-template-columns: 1fr;
    gap: 30px;
    padding: 36px 24px;
  }

  .login-intro,
  .login-panel {
    justify-self: center;
  }

  .hero-title {
    font-size: 58px;
  }

  .login-panel {
    max-width: 560px;
  }
}

@media (max-width: 640px) {
  .login-shell {
    padding: 24px 16px;
  }

  .hero-title {
    font-size: 38px;
  }

  .hero-copy {
    font-size: 16px;
  }

  .login-panel {
    padding: 24px 18px 20px;
    border-radius: 22px;
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 1ms !important;
    animation-iteration-count: 1 !important;
    scroll-behavior: auto !important;
  }
}
</style>
