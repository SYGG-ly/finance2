<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { getBankCardLogPage } from '../../api/system'
import type { BankCardLogItem } from '../../types'

const state = reactive({
  loading: false,
  list: [] as BankCardLogItem[],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  operationType: '',
  keyword: '',
  dateRange: [] as string[],
})

function buildParams() {
  return {
    pageNum: state.pageNum,
    pageSize: state.pageSize,
    operationType: state.operationType || undefined,
    keyword: state.keyword || undefined,
    startTime: state.dateRange[0] || undefined,
    endTime: state.dateRange[1] || undefined,
  }
}

async function loadData() {
  state.loading = true
  try {
    const data = await getBankCardLogPage(buildParams())
    state.list = data.list
    state.total = data.total
  } finally {
    state.loading = false
  }
}

function resetFilters() {
  state.operationType = ''
  state.keyword = ''
  state.dateRange = []
  state.pageNum = 1
  loadData()
}

function operationText(type: string) {
  const map: Record<string, string> = {
    CREATE: '添加银行卡',
    UPDATE: '修改银行卡',
    UNBIND: '解绑银行卡',
    SET_DEFAULT: '设置默认',
    INCOME: '收入',
    EXPENSE: '支出',
  }
  return map[type] || type
}

function operationTag(type: string) {
  if (type === 'INCOME') return 'success'
  if (type === 'EXPENSE') return 'danger'
  if (type === 'UNBIND') return 'warning'
  return 'info'
}

onMounted(loadData)
</script>

<template>
  <section class="page-card page">
    <div class="page-header">
      <div>
        <h2>银行卡操作日志</h2>
        <p>记录银行卡创建、修改、解绑、默认卡设置，以及绑定银行卡后的收入和支出明细。日志只读，不可编辑、不可删除。</p>
      </div>
      <div class="filters">
        <el-select v-model="state.operationType" placeholder="操作类型" clearable style="width: 150px">
          <el-option label="添加银行卡" value="CREATE" />
          <el-option label="修改银行卡" value="UPDATE" />
          <el-option label="解绑银行卡" value="UNBIND" />
          <el-option label="设置默认" value="SET_DEFAULT" />
          <el-option label="收入" value="INCOME" />
          <el-option label="支出" value="EXPENSE" />
        </el-select>
        <el-date-picker
          v-model="state.dateRange"
          type="datetimerange"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 340px"
        />
        <el-input v-model="state.keyword" placeholder="银行卡/银行/说明" style="width: 180px" @keyup.enter="loadData" />
        <el-button @click="loadData">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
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
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:20%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
            <div v-for="n in 8" :key="n" class="skeleton-t-row">
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:14%" />
              <el-skeleton-item variant="text" style="width:18%" />
              <el-skeleton-item variant="text" style="width:10%" />
              <el-skeleton-item variant="text" style="width:12%" />
              <el-skeleton-item variant="text" style="width:20%" />
              <el-skeleton-item variant="text" style="width:12%" />
            </div>
          </div>
        </template>
<el-table :data="state.list">
      <el-table-column prop="operationType" label="操作类型" min-width="130">
        <template #default="{ row }">
          <el-tag :type="operationTag(row.operationType)">{{ operationText(row.operationType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="cardName" label="银行卡名称" min-width="140" />
      <el-table-column prop="bankName" label="开户银行" min-width="140" />
      <el-table-column prop="cardNoMasked" label="脱敏卡号" min-width="170" />
      <el-table-column prop="amount" label="金额" min-width="120">
        <template #default="{ row }">{{ row.amount ? `¥ ${row.amount}` : '-' }}</template>
      </el-table-column>
      <el-table-column prop="recordId" label="收支记录ID" min-width="120">
        <template #default="{ row }">{{ row.recordId || '-' }}</template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="180" />
      <el-table-column prop="operatorName" label="操作人" min-width="110" />
      <el-table-column prop="operationTime" label="操作时间" min-width="180" />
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
</style>
