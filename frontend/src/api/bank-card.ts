import request from '../utils/request'
import type {
  BankCardItem,
  BankCardQueryParams,
  CardAssociatedRecord,
} from '../types/bank-card'
import type { PageResponse, OperationLogItem } from '../types'

export function getBankCardPage(params: BankCardQueryParams) {
  return request.get<any, PageResponse<BankCardItem>>('/finance/bank-cards', { params })
}

export function getBankCardDetail(id: number) {
  return request.get<any, BankCardItem>('/finance/bank-cards/' + id)
}

export function createBankCard(data: Record<string, unknown>) {
  return request.post<any, BankCardItem>('/finance/bank-cards', data)
}

export function updateBankCard(id: number, data: Record<string, unknown>) {
  return request.put<any, BankCardItem>('/finance/bank-cards/' + id, data)
}

export function toggleBankCardStatus(id: number, status: number) {
  return request.put<any, null>('/finance/bank-cards/' + id + '/status', { status })
}

export function deleteBankCard(id: number) {
  return request.delete<any, null>('/finance/bank-cards/' + id)
}

export function getBankCardRecords(id: number, params: { pageNum?: number; pageSize?: number }) {
  return request.get<any, PageResponse<CardAssociatedRecord>>('/finance/bank-cards/' + id + '/records', { params })
}

export function getEnabledBankCardOptions() {
  return request.get<any, BankCardItem[]>('/finance/bank-cards/options')
}

export function getBankCardLogPage(params: Record<string, unknown>) {
  return request.get<any, PageResponse<OperationLogItem>>('/finance/bank-cards/logs', { params })
}
