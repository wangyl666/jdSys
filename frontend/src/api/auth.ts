import request from '@/utils/request'
import type { LoginParams, LoginResult } from '@/types/user'
import type { User } from '@/types/user'

export function login(data: LoginParams) {
  return request.post<LoginResult>('/auth/login', data)
}

export function getCurrentUser() {
  return request.get<User>('/auth/me')
}

export function logout() {
  return request.post('/auth/logout')
}
