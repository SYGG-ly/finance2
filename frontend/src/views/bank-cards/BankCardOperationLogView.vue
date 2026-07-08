 <script setup lang="ts">
 import { reactive } from 'vue'
 import { getBankCardLogPage } from '../../api/bank-card'
 import type { OperationLogItem } from '../../types'
 
 const state = reactive({
   loading: false,
   list: [] as OperationLogItem[],
   total: 0,
   pageNum: 1,
   pageSize: 10,
   operationType: '',
   operatorName: '',
   dateRange: [] as string[],
 })
 
 function buildParams() {
   return {
     pageNum: state.pageNum,
     pageSize: state.pageSize,
     operationType: state.operationType || undefined,
     operatorName: state.operatorName || undefined,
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
   state.operatorName = ''
   state.dateRange = []
   state.pageNum = 1
   loadData()
 }
 
 loadData()
 </script>
 
 <template>
   <section class="page-card page">
     <div class="page-header">
       <div>
         <h2>银行卡操作日志</h2>
         <p>查看银行卡相关操作记录，按操作类型、操作人和时间范围筛选。</p>
       </div>
       <div class="toolbar">
         <el-input v-model="state.operationType" placeholder="操作类型" style="width: 150px" clearable @keyup.enter="loadData" />
         <el-input v-model="state.operatorName" placeholder="操作人" style="width: 150px" clearable @keyup.enter="loadData" />
         <el-date-picker
           v-model="state.dateRange"
           type="datetimerange"
           start-placeholder="开始时间"
           end-placeholder="结束时间"
           value-format="YYYY-MM-DD HH:mm:ss"
           style="width: 340px"
         />
         <el-button @click="loadData">查询</el-button>
         <el-button @click="resetFilters">重置</el-button>
       </div>
     </div>
 
     <el-table :data="state.list" v-loading="state.loading">
       <el-table-column prop="operationType" label="操作类型" min-width="120" />
       <el-table-column prop="operatorName" label="操作人" min-width="120" />
       <el-table-column prop="requestMethod" label="请求方式" min-width="110" />
       <el-table-column prop="requestUri" label="请求地址" min-width="220" show-overflow-tooltip />
       <el-table-column label="结果" min-width="90">
         <template #default="{ row }">
           <el-tag :type="row.resultStatus === 1 ? 'success' : 'danger'">
             {{ row.resultStatus === 1 ? '成功' : '失败' }}
           </el-tag>
         </template>
       </el-table-column>
       <el-table-column prop="operationTime" label="操作时间" min-width="180" />
       <el-table-column prop="requestParam" label="请求参数" min-width="220" show-overflow-tooltip />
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
