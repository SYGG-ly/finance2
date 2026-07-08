<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { createMenu, deleteMenu, getMenuTree, updateMenu } from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { MenuItem } from '../../types'

const authStore = useAuthStore()
const canEdit = computed(() => authStore.hasPermission('menu:edit'))
const canDelete = computed(() => authStore.hasPermission('menu:delete'))

const list = ref<MenuItem[]>([])
const editingId = ref<number | null>(null)
const formVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  menuName: '',
  menuType: 'MENU',
  parentId: 0,
  routePath: '',
  componentPath: '',
  icon: '',
  sortNo: 1,
  permissionCode: '',
  visible: 1,
  status: 1,
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
}

const flatMenus = computed(() => flattenMenus(list.value))

async function loadData() {
  list.value = await getMenuTree()
}

function flattenMenus(items: MenuItem[]): MenuItem[] {
  return items.flatMap((item) => [item, ...flattenMenus(item.children || [])])
}

function resetForm() {
  form.menuName = ''
  form.menuType = 'MENU'
  form.parentId = 0
  form.routePath = ''
  form.componentPath = ''
  form.icon = ''
  form.sortNo = 1
  form.permissionCode = ''
  form.visible = 1
  form.status = 1
}

function openCreate() {
  editingId.value = null
  resetForm()
  formVisible.value = true
}

function openEdit(row: MenuItem) {
  editingId.value = row.id
  form.menuName = row.menuName
  form.menuType = row.menuType
  form.parentId = row.parentId
  form.routePath = row.routePath || ''
  form.componentPath = row.componentPath || ''
  form.icon = row.icon || ''
  form.sortNo = row.sortNo
  form.permissionCode = row.permissionCode || ''
  form.visible = row.visible
  form.status = row.status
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
      await updateMenu(editingId.value, form)
      ElMessage.success('菜单修改成功')
    } else {
      await createMenu(form)
      ElMessage.success('菜单创建成功')
    }
    closeForm()
    await loadData()
  })
}

async function handleDelete(row: MenuItem) {
  await ElMessageBox.confirm(`确认删除菜单“${row.menuName}”吗？`, '删除确认', { type: 'warning' })
  await deleteMenu(row.id)
  ElMessage.success('菜单删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>菜单管理</h2>
        <p>树形展示系统菜单、路由和权限标识，并支持基础维护。</p>
      </div>
      <el-button v-if="canEdit" type="primary" @click="openCreate">新增菜单</el-button>
    </div>

    <section v-if="formVisible" class="form-panel page-card">
      <div class="form-panel__head">
        <div>
          <h3>{{ editingId ? '编辑菜单' : '新增菜单' }}</h3>
          <p>表单会直接显示在当前页面，不再使用弹窗。</p>
        </div>
        <el-button plain @click="closeForm">收起表单</el-button>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="menu-form">
        <div class="form-grid">
          <el-form-item label="菜单名称" prop="menuName">
            <el-input v-model="form.menuName" />
          </el-form-item>
          <el-form-item label="菜单类型" prop="menuType">
            <el-select v-model="form.menuType" style="width: 100%">
              <el-option label="菜单" value="MENU" />
              <el-option label="目录" value="DIRECTORY" />
              <el-option label="按钮" value="BUTTON" />
            </el-select>
          </el-form-item>
          <el-form-item label="父级菜单">
            <el-select v-model="form.parentId" style="width: 100%">
              <el-option label="根节点" :value="0" />
              <el-option
                v-for="item in flatMenus"
                :key="item.id"
                :label="item.menuName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sortNo" :min="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="路由地址">
            <el-input v-model="form.routePath" />
          </el-form-item>
          <el-form-item label="组件路径">
            <el-input v-model="form.componentPath" />
          </el-form-item>
          <el-form-item label="图标">
            <el-input v-model="form.icon" />
          </el-form-item>
          <el-form-item label="权限标识">
            <el-input v-model="form.permissionCode" />
          </el-form-item>
        </div>

        <div class="form-switches">
          <el-form-item label="是否显示">
            <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
          </el-form-item>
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

    <el-table :data="list" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="menuName" label="菜单名称" min-width="160" />
      <el-table-column prop="menuType" label="类型" min-width="100" />
      <el-table-column prop="routePath" label="路由地址" min-width="180" />
      <el-table-column prop="permissionCode" label="权限标识" min-width="180" />
      <el-table-column prop="sortNo" label="排序" min-width="90" />
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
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

.menu-form {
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
