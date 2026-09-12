/**
 * 展示格式化工具
 */

/** 金额：保留两位小数 */
export function money(value: number | null | undefined): string {
  if (value === null || value === undefined) return '-'
  return `¥${Number(value).toFixed(2)}`
}

/** 日期时间：2026-09-12 10:00 */
export function datetime(value: string | null | undefined): string {
  if (!value) return '-'
  return value.replace('T', ' ').slice(0, 16)
}

/** 订单状态映射 */
export const ORDER_STATUS: Record<string, { label: string; type: 'warning' | 'primary' | 'info' | 'success' | 'danger' }> = {
  PENDING_PAYMENT: { label: '待支付', type: 'warning' },
  PAID: { label: '已支付', type: 'primary' },
  SHIPPED: { label: '已发货', type: 'info' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'danger' },
}

export function orderStatus(status: string) {
  return ORDER_STATUS[status] || { label: status, type: 'info' as const }
}

/** 平台来源类型 */
export const SOURCE_TYPES: Record<string, string> = {
  MOCK: '模拟数据',
  OPEN_API: '开放接口',
  PUBLIC_PAGE: '公开页面',
}
