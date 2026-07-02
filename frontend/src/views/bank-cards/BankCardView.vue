<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import {
  createBankCard,
  getBankCardBalanceTrend,
  getBankCardExpenseRank,
  getBankCardPage,
  unbindBankCard,
  updateBankCard,
  getUserOptions,
} from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { BankCardBalanceTrendItem, BankCardExpenseRankItem, BankCardItem, UserOption } from '../../types'

const authStore = useAuthStore()
const canCreate = computed(() => authStore.hasPermission('bank-card:create'))
const canEdit = computed(() => authStore.hasPermission('bank-card:edit'))
const canUnbind = computed(() => authStore.hasPermission('bank-card:unbind'))
const userOptions = ref<UserOption[]>([])

const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)

const state = reactive({
  loading: false,
  list: [] as BankCardItem[],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  accountType: '',
  status: undefined as number | undefined,
  activeCardId: undefined as number | undefined,
  trend: [] as BankCardBalanceTrendItem[],
  rank: [] as BankCardExpenseRankItem[],
})

const form = reactive({
  cardName: '',
  bankName: '',
  cardNo: '',
  holderName: '',
  accountType: 'DEBIT',
  bindUserId: undefined as number | undefined,
  initialBalance: 0,
  isDefault: 0,
  status: 1,
  remark: '',
})

const rules = {
  cardName: [{ required: true, message: '请输入银行卡名称', trigger: 'blur' }],
  bankName: [{ required: true, message: '请输入开户银行', trigger: 'blur' }],
  cardNo: [{ required: true, message: '请输入银行卡号', trigger: 'blur' }],
  bindUserId: [{ required: true, message: '请选择持卡用户', trigger: 'change' }],
  accountType: [{ required: true, message: '请选择账户类型', trigger: 'change' }],
  initialBalance: [{ required: true, message: '请输入初始余额', trigger: 'blur' }],
}

function buildParams() {
  return {
    pageNum: state.pageNum,
    pageSize: state.pageSize,
    keyword: state.keyword || undefined,
    accountType: state.accountType || undefined,
    status: state.status,
  }
}

async function loadData() {
  state.loading = true
  try {
    const data = await getBankCardPage(buildParams())
    state.list = data.list
    state.total = data.total
    if (!state.activeCardId && state.list.length) {
      state.activeCardId = state.list[0].id
      await loadTrend(state.activeCardId)
    }
  } finally {
    state.loading = false
  }
}

function resetForm() {
  form.cardName = ''
  form.bankName = ''
  form.cardNo = ''
  form.holderName = ''
  form.accountType = 'DEBIT'
  form.bindUserId = undefined
  form.initialBalance = 0
  form.isDefault = 0
  form.status = 1
  form.remark = ''
}

function getUserDisplayName(user?: UserOption) {
  if (!user) {
    return ''
  }
  return user.realName || user.username
}

function getUserOptionLabel(user: UserOption) {
  const displayName = getUserDisplayName(user)
  return displayName === user.username ? displayName : `${displayName}（${user.username}）`
}

function syncHolderNameByUserId(userId?: number) {
  const selectedUser = userOptions.value.find((user) => user.id === userId)
  form.holderName = getUserDisplayName(selectedUser)
}

function handleBindUserChange(userId?: number) {
  syncHolderNameByUserId(userId)
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: BankCardItem) {
  editingId.value = row.id
  form.cardName = row.cardName
  form.bankName = row.bankName
  form.cardNo = row.cardNoLast4
  form.holderName = row.holderName
  form.accountType = row.accountType
  form.bindUserId = row.bindUserId
  form.initialBalance = row.initialBalance
  form.isDefault = row.isDefault
  form.status = row.status
  form.remark = row.remark || ''
  if (form.bindUserId) {
    syncHolderNameByUserId(form.bindUserId)
  }
  dialogVisible.value = true
}

async function loadTrend(id: number) {
  state.activeCardId = id
  state.trend = await getBankCardBalanceTrend(id)
}

async function loadRank() {
  state.rank = await getBankCardExpenseRank()
}

async function submit() {
  if (!formRef.value) {
    return
  }
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }
    syncHolderNameByUserId(form.bindUserId)
    if (editingId.value) {
      await updateBankCard(editingId.value, form)
      ElMessage.success('银行卡修改成功')
    } else {
      await createBankCard(form)
      ElMessage.success('银行卡添加成功')
    }
    dialogVisible.value = false
    await loadData()
  })
}

async function handleUnbind(row: BankCardItem) {
  await ElMessageBox.confirm('解绑银行卡后不可恢复，确认继续吗？', '解绑确认', { type: 'warning' })
  await unbindBankCard(row.id)
  ElMessage.success('银行卡已解绑')
  await loadData()
}

function accountTypeText(type: string) {
  const map: Record<string, string> = {
    DEBIT: '借记卡',
    CREDIT: '信用卡',
    CASH: '现金账户',
    ALIPAY: '支付宝',
    WECHAT: '微信',
  }
  return map[type] || type
}

function resetFilters() {
  state.keyword = ''
  state.accountType = ''
  state.status = undefined
  state.pageNum = 1
  loadData()
}

onMounted(async () => {
  userOptions.value = await getUserOptions()
  await Promise.all([loadData(), loadRank()])
})
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>银行卡列表</h2>
        <p>维护银行卡基础信息，绑定系统用户，余额随收支记录自动变化且不能为负数。</p>
      </div>
      <div class="filters">
        <el-input v-model="state.keyword" placeholder="名称/银行/后四位" style="width: 180px" @keyup.enter="loadData" />
        <el-select v-model="state.accountType" placeholder="账户类型" clearable style="width: 140px">
          <el-option label="借记卡" value="DEBIT" />
          <el-option label="信用卡" value="CREDIT" />
          <el-option label="现金账户" value="CASH" />
          <el-option label="支付宝" value="ALIPAY" />
          <el-option label="微信" value="WECHAT" />
        </el-select>
        <el-select v-model="state.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-button @click="loadData">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
        <el-button v-if="canCreate" type="primary" @click="openCreate">添加银行卡</el-button>
      </div>
    </div>

    
      <el-skeleton :loading="state.loading" animated>
        <template #template>
          <div class="skeleton-table-wrap">
            <div class="skeleton-t-row skeleton-t-head">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:18%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
            <div v-for="n in 8" :key="n" class="skeleton-t-row">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:18%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
          </div>
        </template>
<el-table :data="state.list">
      <el-table-column prop="cardName" label="银行卡名称" min-width="140" />
      <el-table-column prop="bankName" label="开户银行" min-width="140" />
      <el-table-column prop="cardNoMasked" label="脱敏卡号" min-width="170" />
      <el-table-column label="绑定用户" min-width="140">
        <template #default="{ row }">{{ row.bindRealName || row.bindUsername || '-' }}</template>
      </el-table-column>
      <el-table-column prop="accountType" label="账户类型" min-width="110">
        <template #default="{ row }">{{ accountTypeText(row.accountType) }}</template>
      </el-table-column>
      <el-table-column prop="balance" label="当前余额" min-width="120">
        <template #default="{ row }">¥ {{ row.balance }}</template>
      </el-table-column>
      <el-table-column prop="totalIncome" label="总收入" min-width="120">
        <template #default="{ row }">¥ {{ row.totalIncome }}</template>
      </el-table-column>
      <el-table-column prop="totalExpense" label="总支出" min-width="120">
        <template #default="{ row }">¥ {{ row.totalExpense }}</template>
      </el-table-column>
      <el-table-column prop="recordCount" label="收支笔数" min-width="100" />
      <el-table-column prop="isDefault" label="默认" min-width="90">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault === 1" type="success">默认</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="creatorName" label="创建人" min-width="110" />
      <el-table-column label="操作" min-width="230" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link @click="loadTrend(row.id)">趋势</el-button>
          <el-button v-if="canUnbind" link type="danger" @click="handleUnbind(row)">解绑</el-button>
        </template>
      </el-table-column>
    </el-table>
    </el-skeleton>

    <div class="analysis-grid">
      <section class="analysis-card">
        <h3>余额变化</h3>
        <el-table :data="state.trend" size="small">
          <el-table-column prop="label" label="日期" />
          <el-table-column prop="income" label="收入">
            <template #default="{ row }">¥ {{ row.income }}</template>
          </el-table-column>
          <el-table-column prop="expense" label="支出">
            <template #default="{ row }">¥ {{ row.expense }}</template>
          </el-table-column>
          <!-- <el-table-column prop="balance" label="余额">
            <template #default="{ row }">¥ {{ row.balance }}</template>
          </el-table-column> -->
        </el-table>
      </section>

      <section class="analysis-card">
        <h3>银行卡消费排行</h3>
        <el-table :data="state.rank" size="small">
          <el-table-column type="index" label="排名" width="70" />
          <el-table-column label="银行卡" min-width="180">
            <template #default="{ row }">{{ row.cardName }} {{ row.cardNoMasked }}</template>
          </el-table-column>
          <el-table-column prop="expenseAmount" label="消费金额">
            <template #default="{ row }">¥ {{ row.expenseAmount }}</template>
          </el-table-column>
        </el-table>
      </section>
    </div>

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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑银行卡' : '添加银行卡'" width="560px" top="6vh" class="form-dialog">
      <div class="dialog-scroll">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="银行卡名称" prop="cardName">
            <el-input v-model="form.cardName" placeholder="例如：工资卡" />
          </el-form-item>
          <el-form-item label="开户银行" prop="bankName">
            <el-input v-model="form.bankName" placeholder="例如：中国银行" />
          </el-form-item>
          <el-form-item label="银行卡号" prop="cardNo">
            <el-input v-model="form.cardNo" placeholder="保存后仅展示脱敏卡号；编辑时请重新输入完整卡号" />
          </el-form-item>
          <el-form-item label="持卡用户" prop="bindUserId">
            <el-select
              v-model="form.bindUserId"
              clearable
              filterable
              placeholder="请选择用户姓名"
              style="width: 100%"
              @change="handleBindUserChange"
            >
              <el-option
                v-for="user in userOptions"
                :key="user.id"
                :label="getUserOptionLabel(user)"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="初始余额" prop="initialBalance">
            <el-input-number v-model="form.initialBalance" :min="0" :precision="2" :step="100" style="width: 100%" />
          </el-form-item>
          <el-form-item label="账户类型" prop="accountType">
            <el-select v-model="form.accountType" style="width: 100%">
              <el-option label="借记卡" value="DEBIT" />
              <el-option label="信用卡" value="CREDIT" />
              <el-option label="现金账户" value="CASH" />
              <el-option label="支付宝" value="ALIPAY" />
              <el-option label="微信" value="WECHAT" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">启用</el-radio>
              <el-radio :value="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="默认银行卡">
            <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="3" />
          </el-form-item>
        </el-form>
      </div>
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
  gap: 16px;
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #8A7E6E;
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

.analysis-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 18px;
}

.analysis-card {
  border: 1px solid rgba(205,127,50,0.1);
  border-radius: 16px;
  padding: 16px;
  background: rgba(205,127,50,0.04);
}

.analysis-card h3 {
  margin: 0 0 12px;
  font-size: 16px;
  color: #E8E0D0;
}

.dialog-scroll {
  max-height: 62vh;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
