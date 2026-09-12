/**
 * 订单 API
 */
import request from './request'
import type { Order, OrderStatus, PageVO } from '@/types'

export interface OrderCreateData {
  /** 指定商品下单（立即购买）；为空则结算购物车勾选商品 */
  items?: { productId: number; quantity: number }[]
  remark?: string
  fromCart?: boolean
}

// 创建订单
export function createOrder(data: OrderCreateData) {
  return request.post<number>('/orders', data)
}

// 我的订单列表
export function getMyOrders(params: { page?: number; size?: number; status?: OrderStatus | null }) {
  return request.get<PageVO<Order>>('/orders', { params })
}

// 订单详情
export function getOrderDetail(id: number) {
  return request.get<Order>(`/orders/${id}`)
}

// 模拟支付
export function payOrder(id: number) {
  return request.post<null>(`/orders/${id}/pay`)
}

// 取消订单
export function cancelOrder(id: number) {
  return request.post<null>(`/orders/${id}/cancel`)
}
