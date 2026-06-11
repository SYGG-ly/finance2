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
    <section class="login-intro">
      <span class="eyebrow">Intern AI Coding Project</span>
      <h1>后台权限管理与财务收支记账系统</h1>
      <p>
        覆盖登录认证、角色权限、动态菜单、收支分类、收支记录与金额统计，
        采用 Vue 3 + Spring Boot 的中后台实现方案。
      </p>
      <div class="tags">
        <span>JWT 登录</span>
        <span>RBAC 权限</span>
        <span>财务统计</span>
      </div>
    </section>

    <section class="login-panel page-card">
      <div class="panel-head">
        <h2>系统登录</h2>
        <p>默认账号：admin / 123456</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password size="large" />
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
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.2fr 0.9fr;
  align-items: center;
  gap: 56px;
  padding: 48px 72px;
}

.login-intro h1 {
  font-size: 54px;
  line-height: 1.08;
  margin: 20px 0 18px;
  color: #0f172a;
}

.login-intro p {
  max-width: 640px;
  font-size: 18px;
  color: #475569;
}

.eyebrow {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(14, 165, 233, 0.12);
  color: #0369a1;
  font-size: 13px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.tags {
  display: flex;
  gap: 12px;
  margin-top: 28px;
  flex-wrap: wrap;
}

.tags span {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(226, 232, 240, 0.9);
  color: #334155;
}

.login-panel {
  padding: 34px 32px;
}

.panel-head h2 {
  margin: 0;
  font-size: 28px;
}

.panel-head p {
  margin: 8px 0 24px;
  color: #64748b;
}

.submit-btn {
  width: 100%;
  margin-top: 10px;
  height: 48px;
}
</style>
