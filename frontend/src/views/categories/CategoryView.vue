<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { createCategory, deleteCategory, getCategories, updateCategory } from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { CategoryItem } from '../../types'

const authStore = useAuthStore()
const canEdit = computed(() => authStore.hasPermission('category:edit'))
const canDelete = computed(() => authStore.hasPermission('category:delete'))

const list = ref<CategoryItem[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const state = reactive({
  categoryType: '',
  status: undefined as number | undefined,
})
const form = reactive({
  categoryName: '',
  categoryType: 'INCOME',
  sortNo: 1,
  status: 1,
  remark: '',
})

const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  categoryType: [{ required: true, message: '请选择分类类型', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    list.value = await getCategories({
      categoryType: state.categoryType || undefined,
      status: state.status,
    })
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  state.categoryType = ''
  state.status = undefined
  loadData()
}

function openCreate() {
  editingId.value = null
  form.categoryName = ''
  form.categoryType = 'INCOME'
  form.sortNo = 1
  form.status = 1
  form.remark = ''
  dialogVisible.value = true
}

function openEdit(row: CategoryItem) {
  editingId.value = row.id
  form.categoryName = row.categoryName
  form.categoryType = row.categoryType
  form.sortNo = row.sortNo
  form.status = row.status
  form.remark = row.remark || ''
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
      await updateCategory(editingId.value, form)
      ElMessage.success('分类修改成功')
    } else {
      await createCategory(form)
      ElMessage.success('分类创建成功')
    }
    dialogVisible.value = false
    await loadData()
  })
}

async function handleDelete(row: CategoryItem) {
  await ElMessageBox.confirm(`确认删除分类“${row.categoryName}”吗？`, '删除确认', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('分类删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>收支分类管理</h2>
        <p>维护收入与支出分类，并支持按类型和状态筛选。</p>
      </div>
      <div class="toolbar">
        <el-select v-model="state.categoryType" placeholder="分类类型" clearable style="width: 140px">
          <el-option label="收入" value="INCOME" />
          <el-option label="支出" value="EXPENSE" />
        </el-select>
        <el-select v-model="state.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button @click="loadData">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
        <el-button v-if="canEdit" type="primary" @click="openCreate">新增分类</el-button>
      </div>
    </div>

    
      <el-skeleton :loading="loading" animated>
        <template #template>
          <div class="skeleton-table-wrap">
            <div class="skeleton-t-row skeleton-t-head">
              <el-skeleton-item variant="text" style="width:20%" />
              <el-skeleton-item variant="text" style="width:16%" />
              <el-skeleton-item variant="text" style="width:24%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
            <div v-for="n in 8" :key="n" class="skeleton-t-row">
              <el-skeleton-item variant="text" style="width:20%" />
              <el-skeleton-item variant="text" style="width:16%" />
              <el-skeleton-item variant="text" style="width:24%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
          </div>
        </template>
<el-table :data="list">
      <el-table-column prop="categoryName" label="分类名称" min-width="160" />
      <el-table-column label="类型" min-width="120">
        <template #default="{ row }">
          <el-tag :type="row.categoryType === 'INCOME' ? 'success' : 'danger'">
            {{ row.categoryType === 'INCOME' ? '收入' : '支出' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortNo" label="排序" min-width="90" />
      <el-table-column prop="remark" label="备注" min-width="220" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    </el-skeleton>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类类型" prop="categoryType">
          <el-select v-model="form.categoryType" style="width: 100%">
            <el-option label="收入" value="INCOME" />
            <el-option label="支出" value="EXPENSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortNo" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
</style>
