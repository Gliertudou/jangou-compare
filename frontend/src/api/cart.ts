/**
 * 购物车 API
 */
import request from './request'
import type { CartVO } from '@/types'

// 我的购物车
export function getCart() {
  return request.get<CartVO>('/cart')
}

// 加入购物车
export function addToCart(productId: number, quantity = 1) {
  return request.post<CartVO>('/cart', { productId, quantity })
}

// 更新购物车项（数量/选中）
export function updateCartItem(itemId: number, data: { quantity?: number; selected?: number }) {
  return request.put<CartVO>(`/cart/${itemId}`, data)
}

// 删除购物车项
export function removeCartItem(itemId: number) {
  return request.delete<CartVO>(`/cart/${itemId}`)
}
