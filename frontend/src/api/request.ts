/**
 * Axios 统一封装：
 * - 自动携带 JWT Token
 * - 统一解析 Result 响应体，直接返回 data
 * - 401 清除登录态并跳转登录页
 */
import axios, { type AxiosRequestConfig, type InternalAxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import type { Result } from '@/types'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const instance = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截：附加 Token
instance.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

// 响应拦截：解包 Result，统一错误提示
instance.interceptors.response.use(
  (response: AxiosResponse<Result>) => {
    const result = response.data
    if (result.code === 200) {
      return result.data as any
    }
    ElMessage.error(result.message || '请求失败')
    return Promise.reject(new Error(result.message))
  },
  (error) => {
    const resp = error.response?.data as Result | undefined
    const msg = resp?.message || error.message || '网络异常'
    // 401：登录失效，清除状态并跳转登录
    if (resp?.code === 401) {
      const userStore = useUserStore()
      userStore.logout()
      ElMessage.warning('登录已过期，请重新登录')
      const current = router.currentRoute.value
      if (current.path.startsWith('/admin')) {
        router.push('/admin/login')
      } else {
        router.push({ path: '/login', query: { redirect: current.fullPath } })
      }
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  },
)

/**
 * 类型安全的请求方法：拦截器已解包 Result.data，
 * 此处将返回类型修正为业务数据 T（而非 AxiosResponse）
 */
const request = {
  get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return instance.get(url, config) as unknown as Promise<T>
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return instance.post(url, data, config) as unknown as Promise<T>
  },
  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return instance.put(url, data, config) as unknown as Promise<T>
  },
  delete<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return instance.delete(url, config) as unknown as Promise<T>
  },
}

export default request
