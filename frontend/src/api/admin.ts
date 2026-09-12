/**
 * 后台管理 API（全部需要 ADMIN 角色）
 */
import request from './request'
import type {
  Category, CollectLog, CollectTask, Dashboard, Order, OrderStatus,
  PageVO, Payment, Platform, Product, UserInfo,
} from '@/types'

/* ---------------- 用户管理 ---------------- */

export function adminGetUsers(params: { page?: number; size?: number; keyword?: string }) {
  return request.get<PageVO<UserInfo>>('/admin/users', { params })
}
export function adminCreateUser(data: { username: string; password: string; nickname?: string; role: string; status?: number }) {
  return request.post<null>('/admin/users', data)
}
export function adminUpdateUser(id: number, data: { nickname?: string; phone?: string; email?: string; role?: string; status?: number }) {
  return request.put<null>(`/admin/users/${id}`, data)
}
export function adminResetPassword(id: number, newPassword: string) {
  return request.put<null>(`/admin/users/${id}/reset-password`, { newPassword })
}
export function adminDeleteUser(id: number) {
  return request.delete<null>(`/admin/users/${id}`)
}

/* ---------------- 分类管理 ---------------- */

export function adminGetCategories() {
  return request.get<Category[]>('/admin/categories')
}
export function adminCreateCategory(data: { name: string; icon?: string; sort?: number; status?: number }) {
  return request.post<null>('/admin/categories', data)
}
export function adminUpdateCategory(id: number, data: { name: string; icon?: string; sort?: number; status?: number }) {
  return request.put<null>(`/admin/categories/${id}`, data)
}
export function adminDeleteCategory(id: number) {
  return request.delete<null>(`/admin/categories/${id}`)
}

/* ---------------- 商品管理 ---------------- */

export interface ProductFormData {
  name: string
  categoryId: number
  image?: string
  description?: string
  price: number
  stock: number
  status?: number
}

export function adminGetProducts(params: { page?: number; size?: number; categoryId?: number | null; keyword?: string; status?: number | null }) {
  return request.get<PageVO<Product>>('/admin/products', { params })
}
export function adminGetProduct(id: number) {
  return request.get<Product>(`/admin/products/${id}`)
}
export function adminCreateProduct(data: ProductFormData) {
  return request.post<null>('/admin/products', data)
}
export function adminUpdateProduct(id: number, data: ProductFormData) {
  return request.put<null>(`/admin/products/${id}`, data)
}
export function adminDeleteProduct(id: number) {
  return request.delete<null>(`/admin/products/${id}`)
}

/* ---------------- 订单管理 ---------------- */

export function adminGetOrders(params: { page?: number; size?: number; status?: string | null; orderNo?: string }) {
  return request.get<PageVO<Order>>('/admin/orders', { params })
}
export function adminUpdateOrderStatus(id: number, status: OrderStatus) {
  return request.put<null>(`/admin/orders/${id}/status`, { status })
}

/* ---------------- 支付记录 ---------------- */

export function adminGetPayments(params: { page?: number; size?: number; status?: string | null; orderNo?: string }) {
  return request.get<PageVO<Payment>>('/admin/payments', { params })
}

/* ---------------- 平台管理 ---------------- */

export function adminGetPlatforms() {
  return request.get<Platform[]>('/admin/platforms')
}
export function adminCreatePlatform(data: { name: string; code: string; logo?: string; sourceType: string; baseUrl?: string; status?: number }) {
  return request.post<null>('/admin/platforms', data)
}
export function adminUpdatePlatform(id: number, data: { name: string; code: string; logo?: string; sourceType: string; baseUrl?: string; status?: number }) {
  return request.put<null>(`/admin/platforms/${id}`, data)
}
export function adminDeletePlatform(id: number) {
  return request.delete<null>(`/admin/platforms/${id}`)
}

/* ---------------- 采集任务 ---------------- */

export function adminGetTasks(params: { page?: number; size?: number }) {
  return request.get<PageVO<CollectTask>>('/admin/collect-tasks', { params })
}
export function adminCreateTask(data: { name: string; platformId: number; cron: string; enabled?: number; retryCount?: number; timeoutSeconds?: number }) {
  return request.post<null>('/admin/collect-tasks', data)
}
export function adminUpdateTask(id: number, data: { name: string; platformId: number; cron: string; enabled?: number; retryCount?: number; timeoutSeconds?: number }) {
  return request.put<null>(`/admin/collect-tasks/${id}`, data)
}
export function adminDeleteTask(id: number) {
  return request.delete<null>(`/admin/collect-tasks/${id}`)
}
// 手动触发一次执行（异步）
export function adminRunTask(id: number) {
  return request.post<null>(`/admin/collect-tasks/${id}/run`)
}

/* ---------------- 采集日志 ---------------- */

export function adminGetLogs(params: { page?: number; size?: number; taskId?: number | null; platformId?: number | null; status?: string | null }) {
  return request.get<PageVO<CollectLog>>('/admin/collect-logs', { params })
}

/* ---------------- 数据看板 ---------------- */

export function adminGetDashboard() {
  return request.get<Dashboard>('/admin/dashboard/stats')
}
