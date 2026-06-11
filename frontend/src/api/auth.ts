import request from '../utils/request'
import type { LoginUser } from '../types'

export function login(data: { username: string; password: string }) {
  return request.post<any, LoginUser>('/auth/login', data)
}

export function getCurrentUser() {
  return request.get<any, LoginUser>('/auth/currentUser')
}
