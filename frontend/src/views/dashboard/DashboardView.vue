<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getDashboard, streamOperationLogAudit } from '../../api/system'
import { useAuthStore } from '../../store/auth'
import type { DashboardData } from '../../types'

const authStore = useAuthStore()
const loading = ref(false)
const auditLoading = ref(false)
const auditText = ref('')
const auditError = ref('')
const trendRef = ref<HTMLElement | null>(null)
const ratioRef = ref<HTMLElement | null>(null)
const recentRef = ref<HTMLElement | null>(null)
const isSuperAdmin = computed(() => authStore.user?.roleCode === 'SUPER_ADMIN')

const data = reactive<DashboardData>({
  overview: {
    totalIncome: 0,
    totalExpense: 0,
    balance: 0,
  },
  monthlyTrend: [],
  expenseCategoryRatio: [],
  recentSevenDays: [],
})

async function loadData() {
  loading.value = true
  try {
    const result = await getDashboard()
    data.overview = result.overview
    data.monthlyTrend = result.monthlyTrend
    data.expenseCategoryRatio = result.expenseCategoryRatio
    data.recentSevenDays = result.recentSevenDays
  } finally {
    loading.value = false
    await nextTick()
    renderCharts()
  }
}

async function loadAudit() {
  if (!isSuperAdmin.value) {
    return
  }

  auditLoading.value = true
  auditText.value = ''
  auditError.value = ''
  let hasResult = false

  try {
    await streamOperationLogAudit({
      onMessage: (chunk) => {
        auditText.value += chunk
        hasResult = true
      },
      onError: (message) => {
        auditError.value = message
      },
      onDone: () => {
        auditLoading.value = false
        if (!hasResult && !auditError.value) {
          auditError.value = '日志智能审计暂无返回结果，请稍后重试'
        }
      },
    })
  } catch (error) {
    auditLoading.value = false
    auditError.value = error instanceof Error ? error.message : '日志智能审计暂时不可用'
    ElMessage.error(auditError.value)
  }
}

function renderCharts() {
  if (trendRef.value) {
    const chart = echarts.init(trendRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { top: 0 },
      xAxis: { type: 'category', data: data.monthlyTrend.map((item) => item.label) },
      yAxis: { type: 'value' },
      series: [
        { name: '收入', type: 'line', smooth: true, data: data.monthlyTrend.map((item) => item.income) },
        { name: '支出', type: 'line', smooth: true, data: data.monthlyTrend.map((item) => item.expense) },
      ],
    })
  }

  if (ratioRef.value) {
    const chart = echarts.init(ratioRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['40%', '72%'],
          data: data.expenseCategoryRatio.map((item) => ({ name: item.categoryName, value: item.amount })),
        },
      ],
    })
  }

  if (recentRef.value) {
    const chart = echarts.init(recentRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { top: 0 },
      xAxis: { type: 'category', data: data.recentSevenDays.map((item) => item.label) },
      yAxis: { type: 'value' },
      series: [
        { name: '收入', type: 'bar', data: data.recentSevenDays.map((item) => item.income) },
        { name: '支出', type: 'bar', data: data.recentSevenDays.map((item) => item.expense) },
      ],
    })
  }
}

onMounted(async () => {
  await loadData()
  await loadAudit()
})
</script>

<template>
  <section class="dashboard">
  <el-skeleton :loading="loading" animated>
    <template #template>
      <div class="skeleton-stat-grid">
        <div class="skeleton-stat-card"></div>
        <div class="skeleton-stat-card"></div>
        <div class="skeleton-stat-card"></div>
      </div>
      <div class="skeleton-chart-grid">
        <div class="skeleton-chart-box"></div>
        <div class="skeleton-chart-box"></div>
      </div>
      <div class="skeleton-chart-wide"></div>
    </template>

    <section class="hero page-card">
      <div>
        <h1>工作台</h1>
        <p>查看当前财务总览、月度趋势、分类占比和近七日收支波动。</p>
      </div>
      <div class="hero-grid">
        <article>
          <span>总收入</span>
          <strong>￥ {{ data.overview.totalIncome }}</strong>
        </article>
        <article>
          <span>总支出</span>
          <strong>￥ {{ data.overview.totalExpense }}</strong>
        </article>
        <article>
          <span>当前结余</span>
          <strong>￥ {{ data.overview.balance }}</strong>
        </article>
      </div>
    </section>

    <article v-if="isSuperAdmin" class="page-card audit-card">
      <div class="chart-head">
        <h3>AI 日志审计</h3>
        <p>统计最近 7 天操作日志，生成权限、删除、失败操作等风险结论。</p>
      </div>
      <div class="audit-body">
        <p v-if="auditText" class="audit-text">{{ auditText }}</p>
        <p v-else-if="auditLoading" class="audit-placeholder">正在生成日志审计结论...</p>
        <p v-else-if="auditError" class="audit-error">{{ auditError }}</p>
        <p v-else class="audit-placeholder">暂无审计结果。</p>
      </div>
    </article>

    <section class="chart-grid">
      <article class="page-card chart-card">
        <div class="chart-head">
          <h3>月度收支趋势</h3>
          <p>最近 6 个月收入与支出变化</p>
        </div>
        <div ref="trendRef" class="chart-box"></div>
      </article>
      <article class="page-card chart-card">
        <div class="chart-head">
          <h3>支出分类占比</h3>
          <p>按支出分类聚合金额占比</p>
        </div>
        <div ref="ratioRef" class="chart-box"></div>
      </article>
    </section>

    <article class="page-card chart-card">
      <div class="chart-head">
        <h3>近 7 日收支柱状图</h3>
        <p>观察最近一周收支波动</p>
      </div>
      <div ref="recentRef" class="chart-box chart-box--wide"></div>
    </article>
    </el-skeleton>
</section>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.hero {
  padding: 28px;
}

.hero h1 {
  margin: 0 0 8px;
  font-size: 34px;
}

.hero p {
  color: #8A7E6E;
}

.hero-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.hero-grid article {
  padding: 22px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(205,127,50,0.08), rgba(42,157,143,0.05));
}

.hero-grid span {
  color: #8A7E6E;
}

.hero-grid strong {
  display: block;
  margin-top: 8px;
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
  animation: gold-shimmer 6s ease-in-out infinite;
}

.hero-grid article:nth-child(2) strong {
  animation-delay: 0.6s;
}

.hero-grid article:nth-child(3) strong {
  animation-delay: 1.2s;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 20px;
}

.chart-card {
  padding: 22px 24px;
}

.audit-card {
  padding: 22px 24px;
}

.chart-head h3 {
  margin: 0 0 6px;
  font-size: 18px;
}

.chart-head p {
  margin: 0 0 18px;
  color: #8A7E6E;
}

.chart-box {
  height: 320px;
}

.chart-box--wide {
  height: 360px;
}

.audit-body {
  min-height: 72px;
  display: flex;
  align-items: center;
}

.audit-text {
  margin: 0;
  line-height: 1.8;
  color: #E8E0D0;
  white-space: pre-wrap;
}

.audit-placeholder {
  margin: 0;
  color: #8A7E6E;
}

.audit-error {
  margin: 0;
  color: #dc2626;
}

@keyframes gold-shimmer {
  0% { background-position: 200% center; }
  100% { background-position: -200% center; }
}
</style>

