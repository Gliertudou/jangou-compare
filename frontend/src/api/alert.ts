/**
 * 降价提醒 + 站内通知 API
 */
import request from './request'
import type { NotificationPage, PriceAlert } from '@/types'

// 设置降价提醒（同商品同平台存在则更新）
export function setPriceAlert(data: { productId: number; platformId?: number | null; targetPrice: number }) {
  return request.post<null>('/price-alerts', data)
}

// 我的降价提醒列表
export function getMyAlerts(productId?: number) {
  return request.get<PriceAlert[]>('/price-alerts', { params: { productId } })
}

// 更新提醒（目标价/启停）
export function updatePriceAlert(id: number, data: { targetPrice?: number; enabled?: number }) {
  return request.put<null>(`/price-alerts/${id}`, data)
}

// 删除提醒
export function removePriceAlert(id: number) {
  return request.delete<null>(`/price-alerts/${id}`)
}

// 我的通知（含未读数）
export function getMyNotifications(params: { page?: number; size?: number }) {
  return request.get<NotificationPage>('/notifications', { params })
}

// 标记单条已读
export function markNotificationRead(id: number) {
  return request.put<null>(`/notifications/${id}/read`)
}

// 全部已读
export function markAllNotificationsRead() {
  return request.put<null>('/notifications/read-all')
}
