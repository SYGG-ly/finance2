<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { createUser, getRoles, getUserPage, resetUserPassword, updateUser, updateUserStatus } from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { RoleItem, UserItem } from '../../types'

const authStore = useAuthStore()
const canCreate = computed(() => authStore.hasPermission('user:create'))
const canEdit = computed(() => authStore.hasPermission('user:edit'))
const canReset = computed(() => authStore.hasPermission('user:reset'))

const roles = ref<RoleItem[]>([])
const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)

const state = reactive({
  loading: false,
  keyword: '',
  status: undefined as number | undefined,
  roleId: undefined as number | undefined,
  list: [] as UserItem[],
  total: 0,
  pageNum: 1,
  pageSize: 10,
})

const form = reactive({
  username: '',
  password: '123456',
  realName: '',
  mobile: '',
  roleId: undefined as number | undefined,
  status: 1,
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

async function loadData() {
  state.loading = true
  try {
    const data = await getUserPage({
      pageNum: state.pageNum,
      pageSize: state.pageSize,
      keyword: state.keyword || undefined,
      status: state.status,
      roleId: state.roleId,
    })
    state.list = data.list
    state.total = data.total
  } finally {
    state.loading = false
  }
}

async function loadRoles() {
  roles.value = await getRoles()
}

function resetFilters() {
  state.keyword = ''
  state.status = undefined
  state.roleId = undefined
  state.pageNum = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  form.username = ''
  form.password = '123456'
  form.realName = ''
  form.mobile = ''
  form.roleId = undefined
  form.status = 1
  dialogVisible.value = true
}

function openEdit(row: UserItem) {
  editingId.value = row.id
  form.username = row.username
  form.password = '123456'
  form.realName = row.realName
  form.mobile = row.mobile || ''
  form.roleId = row.roleId
  form.status = row.status
  dialogVisible.value = true
}

async function submit() {
  if (!formRef.value) {
    return
  }
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }
    if (editingId.value) {
      await updateUser(editingId.value, form)
      ElMessage.success('用户修改成功')
    } else {
      await createUser(form)
      ElMessage.success('用户创建成功')
    }
    dialogVisible.value = false
    await loadData()
  })
}

async function handleStatusChange(row: UserItem) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, nextStatus)
  ElMessage.success(nextStatus === 1 ? '用户已启用' : '用户已禁用')
  await loadData()
}

async function handleResetPassword(row: UserItem) {
  await resetUserPassword(row.id)
  ElMessage.success(`已将 ${row.username} 的密码重置为 123456`)
}

onMounted(async () => {
  await loadRoles()
  await loadData()
})
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <p>查看用户列表、角色归属和账号状态，并支持多条件筛选、新增、编辑和重置密码。</p>
      </div>
      <div class="toolbar">
        <el-input v-model="state.keyword" placeholder="搜索账号或姓名" style="width: 220px" @keyup.enter="loadData" />
        <el-select v-model="state.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-select v-model="state.roleId" placeholder="角色" clearable style="width: 160px">
          <el-option v-for="item in roles" :key="item.id" :label="item.roleName" :value="item.id" />
        </el-select>
        <el-button @click="loadData">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
        <el-button v-if="canCreate" type="primary" @click="openCreate">新增用户</el-button>
      </div>
    </div>

    

      <el-skeleton :loading="state.loading" animated>
        <template #template>
          <div class="skeleton-table-wrap">
            <div class="skeleton-t-row skeleton-t-head">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:18%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
            </div>
            <div v-for="n in 8" :key="n" class="skeleton-t-row">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:18%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
            </div>
          </div>
        </template>
<el-table :data="state.list">
      <el-table-column prop="username" label="账号" min-width="140" />
      <el-table-column prop="realName" label="姓名" min-width="120" />
      <el-table-column prop="mobile" label="手机号" min-width="140" />
      <el-table-column prop="roleName" label="角色" min-width="140" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" min-width="240" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="canEdit" link type="warning" @click="handleStatusChange(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
          <el-button v-if="canReset" link type="danger" @click="handleResetPassword(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>
    </el-skeleton>

    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :current-page="state.pageNum"
        :page-size="state.pageSize"
        :total="state.total"
        @current-change="(page: number) => { state.pageNum = page; loadData() }"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="540px" top="5vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item v-if="!editingId" label="初始密码">
          <el-input v-model="form.password" placeholder="默认 123456" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.mobile" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" style="width: 100%">
            <el-option v-for="item in roles" :key="item.id" :label="item.roleName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.page {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
  gap: 16px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #64748b;
}

.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
