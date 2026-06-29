<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import {
  batchDeleteRecords,
  createRecord,
  deleteRecord,
  exportRecords,
  getBankCardOptions,
  getCategoryOptions,
  getRecordDetail,
  getRecordPage,
  getRecordStatistics,
  updateRecord,
} from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { BankCardOption, CategoryItem, RecordItem, RecordQueryParams } from '../../types'

const authStore = useAuthStore()
const canCreate = computed(() => authStore.hasPermission('record:create'))
const canEdit = computed(() => authStore.hasPermission('record:edit'))
const canDelete = computed(() => authStore.hasPermission('record:delete'))
const canExport = computed(() => authStore.hasPermission('record:export'))

const formRef = ref<FormInstance>()
const tableRef = ref()
const categories = ref<CategoryItem[]>([])
const bankCards = ref<BankCardOption[]>([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const editingId = ref<number | null>(null)
const detail = ref<RecordItem | null>(null)
const selectedIds = ref<number[]>([])

const state = reactive({
  loading: false,
  list: [] as RecordItem[],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  recordType: '',
  categoryId: undefined as number | undefined,
  bankCardId: undefined as number | undefined,
  keyword: '',
  dateRange: [] as string[],
  quickRange: '',
  stats: {
    totalIncome: 0,
    totalExpense: 0,
    balance: 0,
  },
})

const form = reactive({
  recordType: 'INCOME',
  categoryId: undefined as number | undefined,
  bankCardId: undefined as number | undefined,
  amount: undefined as number | undefined,
  businessDate: '' as string | Date,
  remark: '',
})

const rules = {
  recordType: [{ required: true, message: '请选择收支类型', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  businessDate: [{ required: true, message: '请选择收支日期', trigger: 'change' }],
}

function pad(num: number) {
  return String(num).padStart(2, '0')
}

function normalizeDateTime(value: string | Date) {
  if (value instanceof Date) {
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())} ${pad(value.getHours())}:${pad(value.getMinutes())}:${pad(value.getSeconds())}`
  }
  if (!value) {
    return ''
  }
  return value.replace('T', ' ').slice(0, 19)
}

function buildQueryParams(): RecordQueryParams {
  return {
    pageNum: state.pageNum,
    pageSize: state.pageSize,
    recordType: state.recordType || undefined,
    categoryId: state.categoryId,
    bankCardId: state.bankCardId,
    keyword: state.keyword || undefined,
    startDate: state.dateRange[0] || undefined,
    endDate: state.dateRange[1] || undefined,
  }
}

async function loadBaseOptions() {
  const [categoryOptions, bankCardOptions] = await Promise.all([
    getCategoryOptions({ status: 1 }),
    getBankCardOptions(),
  ])
  categories.value = categoryOptions
  bankCards.value = bankCardOptions
}

async function loadData() {
  state.loading = true
  try {
    const params = buildQueryParams()
    const [pageData, statData] = await Promise.all([
      getRecordPage(params),
      getRecordStatistics(params),
    ])
    state.list = pageData.list
    state.total = pageData.total
    state.stats = statData
  } finally {
    state.loading = false
  }
}

function availableCategories(type: string) {
  return categories.value.filter((item) => item.categoryType === type)
}

function filterCategories() {
  return categories.value.filter((item) => !state.recordType || item.categoryType === state.recordType)
}

function openCreate() {
  editingId.value = null
  form.recordType = 'INCOME'
  form.categoryId = undefined
  form.bankCardId = undefined
  form.amount = undefined
  form.businessDate = ''
  form.remark = ''
  dialogVisible.value = true
}

async function openDetail(row: RecordItem) {
  detail.value = await getRecordDetail(row.id)
  detailVisible.value = true
}

function openEdit(row: RecordItem) {
  editingId.value = row.id
  form.recordType = row.recordType
  form.categoryId = row.categoryId
  form.bankCardId = row.bankCardId
  form.amount = row.amount
  form.businessDate = normalizeDateTime(row.businessDate)
  form.remark = row.remark || ''
  dialogVisible.value = true
}

function handleSelectionChange(rows: RecordItem[]) {
  selectedIds.value = rows.map((item) => item.id)
}

function applyQuickRange(type: string) {
  const now = new Date()
  const end = new Date(now)
  end.setHours(23, 59, 59, 0)
  const start = new Date(now)
  if (type === 'today') {
    start.setHours(0, 0, 0, 0)
  } else if (type === 'week') {
    const day = start.getDay() || 7
    start.setDate(start.getDate() - day + 1)
    start.setHours(0, 0, 0, 0)
  } else if (type === 'month') {
    start.setDate(1)
    start.setHours(0, 0, 0, 0)
  }
  state.quickRange = type
  state.dateRange = [normalizeDateTime(start), normalizeDateTime(end)]
  state.pageNum = 1
  loadData()
}

function resetFilters() {
  state.recordType = ''
  state.categoryId = undefined
  state.bankCardId = undefined
  state.keyword = ''
  state.dateRange = []
  state.quickRange = ''
  state.pageNum = 1
  loadData()
}

async function submit() {
  if (!formRef.value) {
    return
  }
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }
    const payload = {
      ...form,
      businessDate: normalizeDateTime(form.businessDate),
    }
    if (editingId.value) {
      await updateRecord(editingId.value, payload)
      ElMessage.success('记录修改成功')
    } else {
      await createRecord(payload)
      ElMessage.success('记录创建成功')
    }
    dialogVisible.value = false
    await loadData()
  })
}

async function handleDelete(row: RecordItem) {
  await ElMessageBox.confirm('确认删除这条收支记录吗？', '删除确认', { type: 'warning' })
  await deleteRecord(row.id)
  ElMessage.success('记录删除成功')
  await loadData()
}

async function handleBatchDelete() {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的记录')
    return
  }
  await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条记录吗？`, '批量删除确认', { type: 'warning' })
  await batchDeleteRecords(selectedIds.value)
  selectedIds.value = []
  tableRef.value?.clearSelection?.()
  ElMessage.success('批量删除成功')
  await loadData()
}

async function handleExport() {
  const blob = await exportRecords({
    ...buildQueryParams(),
    ids: selectedIds.value.length ? selectedIds.value : undefined,
  })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '收支记录导出.xlsx'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

onMounted(async () => {
  await loadBaseOptions()
  await loadData()
})
</script>

<template>
  <section class="record-page">
    <div class="stat-grid">
      <article class="page-card stat-card">
        <span>总收入</span>
        <strong>¥ {{ state.stats.totalIncome }}</strong>
      </article>
      <article class="page-card stat-card">
        <span>总支出</span>
        <strong>¥ {{ state.stats.totalExpense }}</strong>
      </article>
      <article class="page-card stat-card">
        <span>当前结余</span>
        <strong>¥ {{ state.stats.balance }}</strong>
      </article>
    </div>

    <section class="page-card page">
      <div class="page-header">
        <div>
          <h2>收支记录管理</h2>
          <p>支持按类型、分类、时间范围和备注关键词筛选，并提供详情、批量删除和导出。</p>
        </div>
        <div class="filters">
          <el-select v-model="state.recordType" placeholder="收支类型" clearable style="width: 140px">
            <el-option label="收入" value="INCOME" />
            <el-option label="支出" value="EXPENSE" />
          </el-select>
          <el-select v-model="state.categoryId" placeholder="分类" clearable style="width: 160px">
            <el-option
              v-for="item in filterCategories()"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
          <el-select v-model="state.bankCardId" placeholder="银行卡" clearable style="width: 180px">
            <el-option
              v-for="item in bankCards"
              :key="item.id"
              :label="`${item.cardName} ${item.cardNoMasked}`"
              :value="item.id"
            />
          </el-select>
          <el-date-picker
            v-model="state.dateRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 340px"
          />
          <el-input v-model="state.keyword" placeholder="备注关键词" style="width: 180px" @keyup.enter="loadData" />
          <el-button :type="state.quickRange === 'today' ? 'primary' : 'default'" plain @click="applyQuickRange('today')">今日</el-button>
          <el-button :type="state.quickRange === 'week' ? 'primary' : 'default'" plain @click="applyQuickRange('week')">本周</el-button>
          <el-button :type="state.quickRange === 'month' ? 'primary' : 'default'" plain @click="applyQuickRange('month')">本月</el-button>
          <el-button @click="loadData">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
          <el-button v-if="canDelete" @click="handleBatchDelete">批量删除</el-button>
          <el-button v-if="canExport" @click="handleExport">导出</el-button>
          <el-button v-if="canCreate" type="primary" @click="openCreate">新增记录</el-button>
        </div>
      </div>

      
      <el-skeleton :loading="state.loading" animated>
        <template #template>
          <div class="skeleton-table-wrap">
            <div class="skeleton-t-row skeleton-t-head">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
            <div v-for="n in 8" :key="n" class="skeleton-t-row">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
          </div>
        </template>
<el-table ref="tableRef" :data="state.list" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="52" />
        <el-table-column prop="recordType" label="类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.recordType === 'INCOME' ? 'success' : 'danger'">
              {{ row.recordType === 'INCOME' ? '收入' : '支出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" min-width="120" />
        <el-table-column label="银行卡" min-width="180">
          <template #default="{ row }">
            <span v-if="row.bankCardName">{{ row.bankCardName }} {{ row.cardNoMasked }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" min-width="120" />
        <el-table-column prop="businessDate" label="收支日期" min-width="180" />
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column prop="creatorName" label="创建人" min-width="120" />
        <el-table-column label="操作" min-width="190" fixed="right">
          <template #default="{ row }">
            <el-button link @click="openDetail(row)">详情</el-button>
            <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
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
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑记录' : '新增记录'"
      width="560px"
      top="6vh"
      class="form-dialog"
    >
      <div class="dialog-scroll">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="收支类型" prop="recordType">
            <el-select v-model="form.recordType" style="width: 100%" @change="form.categoryId = undefined">
              <el-option label="收入" value="INCOME" />
              <el-option label="支出" value="EXPENSE" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属分类" prop="categoryId">
            <el-select v-model="form.categoryId" style="width: 100%">
              <el-option
                v-for="item in availableCategories(form.recordType)"
                :key="item.id"
                :label="item.categoryName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="金额" prop="amount">
            <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="银行卡">
            <el-select v-model="form.bankCardId" clearable placeholder="可选择银行卡账户" style="width: 100%">
              <el-option
                v-for="item in bankCards"
                :key="item.id"
                :label="`${item.cardName} ${item.cardNoMasked}`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="收支日期" prop="businessDate">
            <el-date-picker
              v-model="form.businessDate"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="请选择收支日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="记录详情" width="520px">
      <el-descriptions v-if="detail" :column="1" border>
        <el-descriptions-item label="收支类型">{{ detail.recordType === 'INCOME' ? '收入' : '支出' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ detail.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="银行卡">
          {{ detail.bankCardName ? `${detail.bankCardName} ${detail.cardNoMasked}` : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="金额">{{ detail.amount }}</el-descriptions-item>
        <el-descriptions-item label="收支日期">{{ detail.businessDate }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </section>
</template>

<style scoped>
.record-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-card {
  padding: 20px 24px;
}

.stat-card span {
  color: #8A7E6E;
}

.stat-card strong {
  display: block;
  margin-top: 10px;
  font-size: 28px;
  background: linear-gradient(
    90deg,
    #3D2B06 0%,
    #5A3E0A 25%,
    #7A5C1E 50%,
    #5A3E0A 75%,
    #3D2B06 100%
  );
  background-size: 200% auto;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: stat-gold-shimmer 6s ease-in-out infinite;
}

.stat-grid article:nth-child(2) strong {
  animation-delay: 0.6s;
}

.stat-grid article:nth-child(3) strong {
  animation-delay: 1.2s;
}

.page {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #64748b;
}

.filters {
  display: flex;
  gap: 12px;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.dialog-scroll {
  max-height: 62vh;
  overflow-y: auto;
  padding-right: 8px;
}

:deep(.form-dialog .el-dialog) {
  max-height: 90vh;
  display: flex;
  flex-direction: column;
}

:deep(.form-dialog .el-dialog__body) {
  overflow: hidden;
}

@keyframes stat-gold-shimmer {
  0% { background-position: 200% center; }
  100% { background-position: -200% center; }
}

</style>
