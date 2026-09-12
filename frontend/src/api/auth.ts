/**
 * 认证与个人中心 API
 */
import request from './request'
import type { LoginVO, UserInfo } from '@/types'

export interface LoginData {
  username: string
  password: string
}

export interface RegisterData {
  username: string
  password: string
  nickname?: string
}

// 注册
export function register(data: RegisterData) {
  return request.post<null>('/auth/register', data)
}

// 登录
export function login(data: LoginData) {
  return request.post<LoginVO>('/auth/login', data)
}

// 当前登录用户信息
export function getMe() {
  return request.get<UserInfo>('/auth/me')
}

// 更新个人资料
export function updateProfile(data: { nickname?: string; phone?: string; email?: string }) {
  return request.put<null>('/users/me', data)
}

// 修改密码
export function updatePassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<null>('/users/me/password', data)
}
