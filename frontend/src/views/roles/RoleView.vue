<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { createRole, deleteRole, getMenuTree, getRoleMenuIds, getRoles, saveRoleMenus, updateRole } from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { MenuItem, RoleItem } from '../../types'

const authStore = useAuthStore()
const canCreate = computed(() => authStore.hasPermission('role:create'))
const canEdit = computed(() => authStore.hasPermission('role:edit'))
const canDelete = computed(() => authStore.hasPermission('role:delete'))
const canGrant = computed(() => authStore.hasPermission('role:grant'))

const list = ref<RoleItem[]>([])
const menuTree = ref<MenuItem[]>([])
const permissionVisible = ref(false)
const editingId = ref<number | null>(null)
const currentRoleId = ref<number | null>(null)
const checkedMenuIds = ref<number[]>([])
const formVisible = ref(false)
const formRef = ref<FormInstance>()
const treeRef = ref()

const form = reactive({
  roleName: '',
  roleCode: '',
  remark: '',
  status: 1,
  menuIds: [] as number[],
})

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
}

async function loadData() {
  list.value = await getRoles()
}

async function loadMenus() {
  menuTree.value = await getMenuTree()
}

function resetForm() {
  form.roleName = ''
  form.roleCode = ''
  form.remark = ''
  form.status = 1
  form.menuIds = []
}

function openCreate() {
  editingId.value = null
  resetForm()
  formVisible.value = true
}

function openEdit(row: RoleItem) {
  editingId.value = row.id
  form.roleName = row.roleName
  form.roleCode = row.roleCode
  form.remark = row.remark || ''
  form.status = row.status
  form.menuIds = []
  formVisible.value = true
}

function closeForm() {
  formVisible.value = false
  editingId.value = null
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
      await updateRole(editingId.value, form)
      ElMessage.success('角色修改成功')
    } else {
      await createRole(form)
      ElMessage.success('角色创建成功')
    }
    closeForm()
    await loadData()
  })
}

async function handleDelete(row: RoleItem) {
  await ElMessageBox.confirm(`确认删除角色“${row.roleName}”吗？`, '删除确认', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('角色删除成功')
  await loadData()
}

async function openPermission(row: RoleItem) {
  currentRoleId.value = row.id
  checkedMenuIds.value = await getRoleMenuIds(row.id)
  permissionVisible.value = true
  setTimeout(() => {
    treeRef.value?.setCheckedKeys(checkedMenuIds.value)
  }, 0)
}

async function savePermission() {
  if (!currentRoleId.value) {
    return
  }
  const checkedKeys = treeRef.value?.getCheckedKeys(false) || []
  const halfCheckedKeys = treeRef.value?.getHalfCheckedKeys() || []
  await saveRoleMenus(currentRoleId.value, [...checkedKeys, ...halfCheckedKeys])
  ElMessage.success('角色权限保存成功')
  permissionVisible.value = false
}

onMounted(async () => {
  await loadData()
  await loadMenus()
})
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>角色管理</h2>
        <p>管理角色定义、角色编码和权限归属。</p>
      </div>
      <el-button v-if="canCreate" type="primary" @click="openCreate">新增角色</el-button>
    </div>

    <section v-if="formVisible" class="form-panel page-card">
      <div class="form-panel__head">
        <div>
          <h3>{{ editingId ? '编辑角色' : '新增角色' }}</h3>
          <p>角色表单直接展示在当前页面，避免弹窗裁切。</p>
        </div>
        <el-button plain @click="closeForm">收起表单</el-button>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="role-form">
        <div class="form-grid">
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="form.roleName" />
          </el-form-item>
          <el-form-item label="角色编码" prop="roleCode">
            <el-input v-model="form.roleCode" />
          </el-form-item>
        </div>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>

        <div class="form-switches">
          <el-form-item label="状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button @click="closeForm">取消</el-button>
          <el-button type="primary" @click="submit">保存</el-button>
        </div>
      </el-form>
    </section>

    <el-table :data="list">
      <el-table-column prop="roleName" label="角色名称" min-width="140" />
      <el-table-column prop="roleCode" label="角色编码" min-width="160" />
      <el-table-column prop="remark" label="备注" min-width="180" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="canGrant" link type="success" @click="openPermission(row)">分配权限</el-button>
          <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="permissionVisible" title="角色权限分配" width="520px">
      <el-tree
        ref="treeRef"
        :data="menuTree"
        node-key="id"
        show-checkbox
        default-expand-all
        :props="{ label: 'menuName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermission">保存权限</el-button>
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
  align-items: center;
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #64748b;
}

.form-panel {
  margin-bottom: 20px;
  padding: 22px 24px;
  border-radius: 18px;
  border: 1px solid rgba(13, 148, 136, 0.18);
  background: linear-gradient(180deg, rgba(240, 253, 250, 0.95), rgba(255, 255, 255, 0.98));
}

.form-panel__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.form-panel__head h3 {
  margin: 0 0 6px;
  font-size: 20px;
  color: var(--el-text-color-primary);
}

.form-panel__head p {
  margin: 0;
  color: #64748b;
}

.role-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.form-switches {
  display: flex;
  gap: 32px;
  margin-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 6px;
}
</style>
