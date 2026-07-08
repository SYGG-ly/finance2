 <script setup lang="ts">
 import { computed, onMounted, reactive, ref } from 'vue'
 import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
 import {
   getBankCardPage,
   getBankCardDetail,
   createBankCard,
   updateBankCard,
   toggleBankCardStatus,
   deleteBankCard,
   getBankCardRecords,
 } from '../../api/bank-card'
 import { useAuthStore } from '../../store/auth'
 import type { BankCardItem, BankCardQueryParams, CardAssociatedRecord } from '../../types/bank-card'
 
 const authStore = useAuthStore()
 const canCreate = computed(() => authStore.hasPermission('bank-card:create'))
 const canEdit = computed(() => authStore.hasPermission('bank-card:edit'))
 const canToggle = computed(() => authStore.hasPermission('bank-card:toggle'))
 const canDelete = computed(() => authStore.hasPermission('bank-card:delete'))
 const canViewRecords = computed(() => authStore.hasPermission('bank-card:view-records'))
 
 const formRef = ref<FormInstance>()
 const dialogVisible = ref(false)
 const detailVisible = ref(false)
 const editingId = ref<number | null>(null)
 const detail = ref<BankCardItem | null>(null)
 const recordsVisible = ref(false)
 const recordsLoading = ref(false)
 const recordsList = ref<CardAssociatedRecord[]>([])
 const recordsTotal = ref(0)
 const recordsPageNum = ref(1)
 const recordsPageSize = ref(10)
 const recordsBankCardId = ref<number>(0)
 const recordsBankCardName = ref('')
 
 const state = reactive({
   loading: false,
   list: [] as BankCardItem[],
   total: 0,
   pageNum: 1,
   pageSize: 10,
   cardName: '',
   bankName: '',
   cardType: '',
   status: undefined as number | undefined,
 })
 
 const form = reactive({
   bankName: '',
   cardName: '',
   cardNumber: '',
   cardType: '储蓄卡',
   initialBalance: 0,
   status: 1,
   remark: '',
 })
 
 const rules = {
   bankName: [{ required: true, message: '请输入银行名称', trigger: 'blur' }],
   cardName: [{ required: true, message: '请输入银行卡名称', trigger: 'blur' }],
   cardNumber: [{ required: true, message: '请输入脱敏卡号', trigger: 'blur' }],
   cardType: [{ required: true, message: '请选择卡类型', trigger: 'change' }],
   initialBalance: [{ required: true, message: '请输入初始余额', trigger: 'blur' }],
   status: [{ required: true, message: '请选择状态', trigger: 'change' }],
 }
 
 const cardTypeOptions = [
   { label: '储蓄卡', value: '储蓄卡' },
   { label: '信用卡', value: '信用卡' },
   { label: '其他', value: '其他' },
 ]
 
 function cardTypeLabel(type: string): string {
   return cardTypeOptions.find((o) => o.value === type)?.label || type
 }
 
 function statusLabel(status: number): string {
   return status === 1 ? '启用' : '禁用'
 }
 
 function buildQueryParams(): BankCardQueryParams {
   return {
     pageNum: state.pageNum,
     pageSize: state.pageSize,
     cardName: state.cardName || undefined,
     bankName: state.bankName || undefined,
     cardType: state.cardType || undefined,
     status: state.status,
   }
 }
 
 async function loadData() {
   state.loading = true
   try {
     const params = buildQueryParams()
     const pageData = await getBankCardPage(params)
     state.list = pageData.list
     state.total = pageData.total
   } finally {
     state.loading = false
   }
 }
 
 function resetFilters() {
   state.cardName = ''
   state.bankName = ''
   state.cardType = ''
   state.status = undefined
   state.pageNum = 1
   loadData()
 }
 
 function openCreate() {
   editingId.value = null
   form.bankName = ''
   form.cardName = ''
   form.cardNumber = ''
   form.cardType = '储蓄卡'
   form.initialBalance = 0
   form.status = 1
   form.remark = ''
   dialogVisible.value = true
 }
 
 function openEdit(row: BankCardItem) {
   editingId.value = row.id
   form.bankName = row.bankName
   form.cardName = row.cardName
   form.cardNumber = row.cardNumber
   form.cardType = row.cardType
   form.initialBalance = row.initialBalance
   form.status = row.status
   form.remark = row.remark || ''
   dialogVisible.value = true
 }
 
 async function openDetail(row: BankCardItem) {
   detail.value = await getBankCardDetail(row.id)
   detailVisible.value = true
 }
 
 async function submit() {
   if (!formRef.value) return
   await formRef.value.validate(async (valid) => {
     if (!valid) return
     const payload = { ...form }
     if (typeof payload.initialBalance === 'number') {
       payload.initialBalance = Number(payload.initialBalance.toFixed(2))
     }
     if (editingId.value) {
       await updateBankCard(editingId.value, payload)
       ElMessage.success('银行卡修改成功')
     } else {
       await createBankCard(payload)
       ElMessage.success('银行卡创建成功')
     }
     dialogVisible.value = false
     await loadData()
   })
 }
 
 async function handleToggleStatus(row: BankCardItem) {
   const newStatus = row.status === 1 ? 0 : 1
   const label = newStatus === 1 ? '启用' : '禁用'
   await ElMessageBox.confirm(`确认${label}银行卡「${row.cardName}」吗？`, `${label}确认`, { type: 'warning' })
   await toggleBankCardStatus(row.id, newStatus)
   ElMessage.success(`${label}成功`)
   await loadData()
 }
 
 async function handleDelete(row: BankCardItem) {
   await ElMessageBox.confirm(`确认删除银行卡「${row.cardName}」吗？删除后关联记录仍保留银行卡信息。`, '删除确认', { type: 'warning' })
   await deleteBankCard(row.id)
   ElMessage.success('银行卡删除成功')
   await loadData()
 }
 
 async function openRecords(row: BankCardItem) {
   recordsBankCardId.value = row.id
   recordsBankCardName.value = row.cardName
   recordsPageNum.value = 1
   recordsVisible.value = true
   await loadRecords()
 }
 
 async function loadRecords() {
   recordsLoading.value = true
   try {
     const pageData = await getBankCardRecords(recordsBankCardId.value, {
       pageNum: recordsPageNum.value,
       pageSize: recordsPageSize.value,
     })
     recordsList.value = pageData.list
     recordsTotal.value = pageData.total
   } finally {
     recordsLoading.value = false
   }
 }
 
 onMounted(loadData)
 </script>
 
 <template>
   <section class="bank-card-page">
     <section class="page-card page">
       <div class="page-header">
         <div>
           <h2>银行卡管理</h2>
           <p>维护银行卡资料，支持按银行名称、银行卡名、卡类型和状态筛选。</p>
         </div>
         <div class="filters">
           <el-input v-model="state.cardName" placeholder="银行卡名称" style="width: 160px" clearable @keyup.enter="loadData" />
           <el-input v-model="state.bankName" placeholder="银行名称" style="width: 160px" clearable @keyup.enter="loadData" />
           <el-select v-model="state.cardType" placeholder="卡类型" clearable style="width: 130px">
             <el-option label="储蓄卡" value="储蓄卡" />
             <el-option label="信用卡" value="信用卡" />
             <el-option label="其他" value="其他" />
           </el-select>
           <el-select v-model="state.status" placeholder="状态" clearable style="width: 110px">
             <el-option label="启用" :value="1" />
             <el-option label="禁用" :value="0" />
           </el-select>
           <el-button @click="loadData">查询</el-button>
           <el-button @click="resetFilters">重置</el-button>
           <el-button v-if="canCreate" type="primary" @click="openCreate">新增银行卡</el-button>
         </div>
       </div>
 
       <el-table :data="state.list" v-loading="state.loading">
         <el-table-column prop="bankName" label="银行名称" min-width="140" />
         <el-table-column prop="cardName" label="银行卡名称" min-width="150" />
         <el-table-column prop="cardNumber" label="脱敏卡号" min-width="160" />
         <el-table-column label="卡类型" min-width="100">
           <template #default="{ row }">
             {{ cardTypeLabel(row.cardType) }}
           </template>
         </el-table-column>
         <el-table-column label="初始余额" min-width="120" align="right">
           <template #default="{ row }">¥ {{ row.initialBalance }}</template>
         </el-table-column>
         <el-table-column label="当前余额" min-width="120" align="right">
           <template #default="{ row }">
             <span :style="{ color: row.currentBalance >= 0 ? '#10b981' : '#ef4444', fontWeight: 600 }">
               ¥ {{ row.currentBalance }}
             </span>
           </template>
         </el-table-column>
         <el-table-column label="状态" min-width="90">
           <template #default="{ row }">
             <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ statusLabel(row.status) }}</el-tag>
           </template>
         </el-table-column>
         <el-table-column prop="remark" label="备注" min-width="160" />
         <el-table-column prop="creatorName" label="创建人" min-width="110" />
         <el-table-column label="操作" min-width="240" fixed="right">
           <template #default="{ row }">
             <el-button link @click="openDetail(row)">详情</el-button>
             <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
             <el-button v-if="canToggle" link :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
               {{ row.status === 1 ? '禁用' : '启用' }}
             </el-button>
             <el-button v-if="canViewRecords" link type="primary" @click="openRecords(row)">关联记录</el-button>
             <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
           </template>
         </el-table-column>
       </el-table>
 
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
       :title="editingId ? '编辑银行卡' : '新增银行卡'"
       width="560px"
       top="6vh"
       class="form-dialog"
     >
       <div class="dialog-scroll">
         <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
           <el-form-item label="银行名称" prop="bankName">
             <el-input v-model="form.bankName" placeholder="请输入银行名称" />
           </el-form-item>
           <el-form-item label="银行卡名称/别名" prop="cardName">
             <el-input v-model="form.cardName" placeholder="请输入银行卡名称或别名" />
           </el-form-item>
           <el-form-item label="脱敏卡号" prop="cardNumber">
             <el-input v-model="form.cardNumber" placeholder="如: **** **** **** 1234" />
           </el-form-item>
           <el-form-item label="卡类型" prop="cardType">
             <el-select v-model="form.cardType" style="width: 100%">
               <el-option label="储蓄卡" value="储蓄卡" />
               <el-option label="信用卡" value="信用卡" />
               <el-option label="其他" value="其他" />
             </el-select>
           </el-form-item>
           <el-form-item label="初始余额" prop="initialBalance">
             <el-input-number v-model="form.initialBalance" :min="0" :precision="2" :step="100" style="width: 100%" />
             <div class="form-hint">此为可编辑的初始余额，当前余额将根据关联收支自动计算</div>
           </el-form-item>
           <el-form-item label="状态" prop="status">
             <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
           </el-form-item>
           <el-form-item label="备注">
             <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="可选备注信息" />
           </el-form-item>
         </el-form>
       </div>
       <template #footer>
         <el-button @click="dialogVisible = false">取消</el-button>
         <el-button type="primary" @click="submit">保存</el-button>
       </template>
     </el-dialog>
 
     <el-dialog v-model="detailVisible" title="银行卡详情" width="580px">
       <el-descriptions v-if="detail" :column="1" border>
         <el-descriptions-item label="银行名称">{{ detail.bankName }}</el-descriptions-item>
         <el-descriptions-item label="银行卡名称">{{ detail.cardName }}</el-descriptions-item>
         <el-descriptions-item label="脱敏卡号">{{ detail.cardNumber }}</el-descriptions-item>
         <el-descriptions-item label="卡类型">{{ cardTypeLabel(detail.cardType) }}</el-descriptions-item>
         <el-descriptions-item label="初始余额">¥ {{ detail.initialBalance }}</el-descriptions-item>
         <el-descriptions-item label="关联收入总计">¥ {{ detail.incomeTotal }}</el-descriptions-item>
         <el-descriptions-item label="关联支出总计">¥ {{ detail.expenseTotal }}</el-descriptions-item>
         <el-descriptions-item label="当前余额">
           <span :style="{ color: detail.currentBalance >= 0 ? '#10b981' : '#ef4444', fontWeight: 600 }">
             ¥ {{ detail.currentBalance }}
           </span>
         </el-descriptions-item>
         <el-descriptions-item label="状态">
           <el-tag :type="detail.status === 1 ? 'success' : 'danger'">{{ statusLabel(detail.status) }}</el-tag>
         </el-descriptions-item>
         <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
         <el-descriptions-item label="创建人">{{ detail.creatorName }}</el-descriptions-item>
         <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
       </el-descriptions>
     </el-dialog>
 
     <el-dialog
       v-model="recordsVisible"
       :title="`关联记录 - ${recordsBankCardName}`"
       width="760px"
       top="6vh"
     >
       <el-table :data="recordsList" v-loading="recordsLoading">
         <el-table-column label="类型" min-width="90">
           <template #default="{ row }">
             <el-tag :type="row.recordType === 'INCOME' ? 'success' : 'danger'">
               {{ row.recordType === 'INCOME' ? '收入' : '支出' }}
             </el-tag>
           </template>
         </el-table-column>
         <el-table-column prop="categoryName" label="分类" min-width="120" />
         <el-table-column label="金额" min-width="110" align="right">
           <template #default="{ row }">¥ {{ row.amount }}</template>
         </el-table-column>
         <el-table-column prop="businessDate" label="收支日期" min-width="180" />
         <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
       </el-table>
       <div class="pager">
         <el-pagination
           background
           layout="total, prev, pager, next"
           :current-page="recordsPageNum"
           :page-size="recordsPageSize"
           :total="recordsTotal"
           @current-change="(page: number) => { recordsPageNum = page; loadRecords() }"
         />
       </div>
     </el-dialog>
   </section>
 </template>
 
 <style scoped>
 .bank-card-page {
   display: flex;
   flex-direction: column;
   gap: 20px;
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
 
 .form-hint {
   font-size: 12px;
   color: #94a3b8;
   margin-top: 4px;
 }
 
 :deep(.form-dialog .el-dialog) {
   max-height: 90vh;
   display: flex;
   flex-direction: column;
 }
 
 :deep(.form-dialog .el-dialog__body) {
   overflow: hidden;
 }
 </style>
