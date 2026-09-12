/**
 * 全局类型定义（与后端 VO/Request 一一对应）
 */

/** 统一响应体 */
export interface Result<T = any> {
  code: number
  message: string
  data: T
}

/** 通用分页 */
export interface PageVO<T> {
  list: T[]
  total: number
  current: number
  size: number
}

/* ---------------- 用户与认证 ---------------- */

export interface UserInfo {
  id: number
  username: string
  nickname: string | null
  phone: string | null
  email: string | null
  avatar: string | null
  role: 'USER' | 'ADMIN'
  status: number
  createdAt: string
}

export interface LoginVO {
  token: string
  user: UserInfo
}

/* ---------------- 分类与商品 ---------------- */

export interface Category {
  id: number
  name: string
  icon: string | null
  sort: number
  status: number
  createdAt: string
}

export interface Product {
  id: number
  name: string
  categoryId: number
  categoryName?: string
  image: string | null
  description: string | null
  price: number
  stock: number
  status: number
  createdAt: string
  /** 比价信息（用户端） */
  lowestFinalPrice?: number
  lowestPlatformName?: string
  platformCount?: number
}

/* ---------------- 购物车 ---------------- */

export interface CartItem {
  id: number
  productId: number
  productName: string
  image: string | null
  price: number
  quantity: number
  selected: boolean
  stock: number
  subtotal: number
}

export interface CartVO {
  id: number
  items: CartItem[]
  totalQuantity: number
  totalAmount: number
  selectedQuantity: number
  selectedAmount: number
}

/* ---------------- 订单与支付 ---------------- */

export type OrderStatus =
  | 'PENDING_PAYMENT'
  | 'PAID'
  | 'SHIPPED'
  | 'COMPLETED'
  | 'CANCELLED'

export interface OrderItem {
  productId: number
  productName: string
  image: string | null
  price: number
  quantity: number
  subtotal: number
}

export interface Order {
  id: number
  orderNo: string
  userId: number
  username?: string
  totalAmount: number
  status: OrderStatus
  remark: string | null
  createdAt: string
  payTime: string | null
  items?: OrderItem[]
  itemCount?: number
  firstImage?: string | null
  summary?: string
}

export interface Payment {
  id: number
  orderId: number
  orderNo: string
  userId: number
  username?: string
  amount: number
  status: string
  payMethod: string
  payTime: string | null
  createdAt: string
}

/* ---------------- 比价 ---------------- */

export interface PlatformPrice {
  platformId: number
  platformName: string
  platformCode: string
  platformLogo: string | null
  platformProductId: number
  platformProductName: string
  url: string | null
  currentPrice: number
  shippingFee: number
  couponAmount: number
  finalPrice: number
  updateTime: string
  lowest: boolean
}

export interface HistoryPoint {
  capturedAt: string
  finalPrice: number
}

export interface PlatformSeries {
  platformId: number
  platformName: string
  platformProductId: number
  points: HistoryPoint[]
}

export interface Platform {
  id: number
  name: string
  code: string
  logo: string | null
  sourceType: string
  baseUrl: string | null
  status: number
  createdAt: string
}

/* ---------------- 降价提醒 ---------------- */

export interface PriceAlert {
  id: number
  productId: number
  productName: string
  image: string | null
  platformId: number | null
  platformName: string | null
  targetPrice: number
  enabled: boolean
  currentFinalPrice: number | null
  currentPlatformName: string | null
  lastNotifiedAt: string | null
  createdAt: string
}

/* ---------------- 通知 ---------------- */

export interface Notification {
  id: number
  type: 'SYSTEM' | 'PRICE_DROP'
  title: string
  content: string
  isRead: number
  createdAt: string
}

export interface NotificationPage {
  list: Notification[]
  total: number
  unreadCount: number
}

/* ---------------- 采集任务与日志 ---------------- */

export interface CollectTask {
  id: number
  name: string
  platformId: number
  platformName: string
  cron: string
  enabled: number
  retryCount: number
  timeoutSeconds: number
  lastRunTime: string | null
  nextRunTime: string | null
  createdAt: string
}

export interface CollectLog {
  id: number
  taskId: number | null
  taskName: string | null
  platformId: number | null
  platformName: string | null
  status: 'SUCCESS' | 'FAILED'
  message: string | null
  itemsCount: number
  costMs: number
  createdAt: string
}

/* ---------------- 数据看板 ---------------- */

export interface TrendPoint {
  date: string
  amount: number
  orders: number
}

export interface NameValue {
  name: string
  value: number
}

export interface TopProduct {
  name: string
  sales: number
  amount: number
}

export interface Dashboard {
  totalSales: number
  totalOrders: number
  totalUsers: number
  totalProducts: number
  salesTrend: TrendPoint[]
  orderStatus: NameValue[]
  topProducts: TopProduct[]
}
