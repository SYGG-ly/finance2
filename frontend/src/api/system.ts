import axios from 'axios'
import request from '../utils/request'
import { getToken } from '../utils/storage'
import type {
  CategoryItem,
  BankCardItem,
  BankCardBalanceTrendItem,
  BankCardExpenseRankItem,
  BankCardLogItem,
  BankCardOption,
  DashboardData,
  MenuItem,
  OperationLogItem,
  PageResponse,
  RecordQueryParams,
  RecordItem,
  RoleItem,
  StatisticsData,
  UserItem,
  UserOption,
} from '../types'


export function getUserOptions() {
    return request.get<any, UserOption[]>('/users/options')
}

export function getUserPage(params: Record<string, unknown>) {
  return request.get<any, PageResponse<UserItem>>('/users', { params })
}

export function createUser(data: Record<string, unknown>) {
  return request.post<any, UserItem>('/users', data)
}

export function updateUser(id: number, data: Record<string, unknown>) {
  return request.put<any, UserItem>(`/users/${id}`, data)
}

export function updateUserStatus(id: number, status: number) {
  return request.put<any, null>(`/users/${id}/status`, { status })
}

export function resetUserPassword(id: number) {
  return request.put<any, null>(`/users/${id}/reset-password`)
}

export function getRoles() {
  return request.get<any, RoleItem[]>('/roles')
}

export function createRole(data: Record<string, unknown>) {
  return request.post<any, RoleItem>('/roles', data)
}

export function updateRole(id: number, data: Record<string, unknown>) {
  return request.put<any, RoleItem>(`/roles/${id}`, data)
}

export function deleteRole(id: number) {
  return request.delete<any, null>(`/roles/${id}`)
}

export function getRoleMenuIds(id: number) {
  return request.get<any, number[]>(`/roles/${id}/menus`)
}

export function saveRoleMenus(id: number, menuIds: number[]) {
  return request.put<any, null>(`/roles/${id}/menus`, { menuIds })
}

export function getMenuTree() {
  return request.get<any, MenuItem[]>('/menus/tree')
}

export function createMenu(data: Record<string, unknown>) {
  return request.post<any, MenuItem>('/menus', data)
}

export function updateMenu(id: number, data: Record<string, unknown>) {
  return request.put<any, MenuItem>(`/menus/${id}`, data)
}

export function deleteMenu(id: number) {
  return request.delete<any, null>(`/menus/${id}`)
}

export function getCategories(params: Record<string, unknown> = {}) {
  return request.get<any, CategoryItem[]>('/finance/categories', { params })
}

export function getCategoryOptions(params: Record<string, unknown> = {}) {
  return request.get<any, CategoryItem[]>('/finance/categories/options', { params })
}

export function createCategory(data: Record<string, unknown>) {
  return request.post<any, CategoryItem>('/finance/categories', data)
}

export function updateCategory(id: number, data: Record<string, unknown>) {
  return request.put<any, CategoryItem>(`/finance/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete<any, null>(`/finance/categories/${id}`)
}

export function getRecordPage(params: RecordQueryParams) {
  return request.get<any, PageResponse<RecordItem>>('/finance/records', { params })
}

export function getRecordStatistics(params: RecordQueryParams) {
  return request.get<any, StatisticsData>('/finance/records/statistics', { params })
}

export function getDashboard() {
  return request.get<any, DashboardData>('/finance/dashboard')
}

export function createRecord(data: Record<string, unknown>) {
  return request.post<any, RecordItem>('/finance/records', data)
}

export function updateRecord(id: number, data: Record<string, unknown>) {
  return request.put<any, RecordItem>(`/finance/records/${id}`, data)
}

export function deleteRecord(id: number) {
  return request.delete<any, null>(`/finance/records/${id}`)
}

export function batchDeleteRecords(ids: number[]) {
  return request.post<any, null>('/finance/records/batch-delete', { ids })
}

export function getRecordDetail(id: number) {
  return request.get<any, RecordItem>(`/finance/records/${id}`)
}

export function getBankCardPage(params: Record<string, unknown>) {
  return request.get<any, PageResponse<BankCardItem>>('/finance/bank-cards', { params })
}

export function getBankCardOptions() {
  return request.get<any, BankCardOption[]>('/finance/bank-cards/options')
}

export function createBankCard(data: Record<string, unknown>) {
  return request.post<any, BankCardItem>('/finance/bank-cards', data)
}

export function updateBankCard(id: number, data: Record<string, unknown>) {
  return request.put<any, BankCardItem>(`/finance/bank-cards/${id}`, data)
}

export function unbindBankCard(id: number) {
  return request.put<any, null>(`/finance/bank-cards/${id}/unbind`)
}

export function setDefaultBankCard(id: number) {
  return request.put<any, BankCardItem>(`/finance/bank-cards/${id}/default`)
}

export function getBankCardBalanceTrend(id: number) {
  return request.get<any, BankCardBalanceTrendItem[]>(`/finance/bank-cards/${id}/balance-trend`)
}

export function getBankCardExpenseRank() {
  return request.get<any, BankCardExpenseRankItem[]>('/finance/bank-cards/expense-rank')
}

export function getBankCardLogPage(params: Record<string, unknown>) {
  return request.get<any, PageResponse<BankCardLogItem>>('/finance/bank-card-logs', { params })
}

export function exportRecords(params: Record<string, unknown>) {
  const query = new URLSearchParams(
    Object.entries(params)
      .filter(([, value]) => value !== undefined && value !== null && value !== '')
      .reduce<Record<string, string>>((acc, [key, value]) => {
        acc[key] = Array.isArray(value) ? value.join(',') : String(value)
        return acc
      }, {}),
  ).toString()

  return axios.get<Blob>(`/api/finance/export/records${query ? `?${query}` : ''}`, {
    responseType: 'blob',
    headers: {
      Authorization: `Bearer ${getToken()}`,
    },
  }).then((response) => response.data)
}

export function getOperationLogPage(params: Record<string, unknown>) {
  return request.get<any, PageResponse<OperationLogItem>>('/logs', { params })
}

export async function streamOperationLogAudit(
  handlers: {
    onMessage?: (chunk: string) => void
    onError?: (message: string) => void
    onDone?: () => void
  },
) {
  const response = await fetch('/api/logs/audit-stream', {
    headers: {
      Authorization: `Bearer ${getToken()}`,
      Accept: 'text/event-stream',
    },
  })

  if (!response.ok) {
    let message = '日志智能审计请求失败'
    try {
      const payload = await response.json()
      message = payload.message || message
    } catch {
      message = response.status === 403 ? '无权限执行当前操作' : message
    }
    throw new Error(message)
  }

  const reader = response.body?.getReader()
  if (!reader) {
    throw new Error('无法读取审计结果')
  }

  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) {
      handlers.onDone?.()
      break
    }

    buffer += decoder.decode(value, { stream: true })
    const blocks = buffer.split('\n\n')
    buffer = blocks.pop() || ''

    for (const block of blocks) {
      const eventMatch = block.match(/event:\s*(.+)/)
      const dataMatch = block.match(/data:\s*([\s\S]+)/)
      const event = eventMatch?.[1]?.trim()
      const data = dataMatch?.[1]?.trim() || ''

      if (event === 'message') {
        handlers.onMessage?.(data)
      } else if (event === 'error') {
        handlers.onError?.(data || '日志智能审计暂时不可用')
      } else if (event === 'done') {
        handlers.onDone?.()
      }
    }
  }
}
