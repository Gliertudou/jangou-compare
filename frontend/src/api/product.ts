/**
 * 商品 / 分类 / 比价 API
 */
import request from './request'
import type { Category, PageVO, PlatformPrice, PlatformSeries } from '@/types'

export interface ProductQuery {
  page?: number
  size?: number
  categoryId?: number | null
  keyword?: string | null
}

// 商品分页列表（公开）
export function getProducts(params: ProductQuery) {
  return request.get<PageVO<import('@/types').Product>>('/products', { params })
}

// 商品详情（公开）
export function getProductDetail(id: number) {
  return request.get<import('@/types').Product>(`/products/${id}`)
}

// 启用中的分类列表（公开）
export function getCategories() {
  return request.get<Category[]>('/categories')
}

// 商品多平台价格列表（公开）
export function getProductPrices(productId: number) {
  return request.get<PlatformPrice[]>(`/compare/products/${productId}/prices`)
}

// 商品最低价平台（公开）
export function getProductLowest(productId: number) {
  return request.get<PlatformPrice>(`/compare/products/${productId}/lowest`)
}

// 商品多平台历史价格趋势（公开，图表用）
export function getProductHistory(productId: number, days = 30) {
  return request.get<PlatformSeries[]>(`/compare/products/${productId}/history`, {
    params: { days },
  })
}

// 单平台商品历史价格（公开）
export function getPlatformHistory(platformProductId: number, days = 30) {
  return request.get<import('@/types').HistoryPoint[]>('/compare/history', {
    params: { platformProductId, days },
  })
}
