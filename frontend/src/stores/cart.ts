/**
 * 购物车状态：数量角标（登录后加载）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCart } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const count = ref(0)

  async function refresh() {
    try {
      const cart = await getCart()
      count.value = cart?.totalQuantity ?? 0
    } catch {
      count.value = 0
    }
  }

  function clear() {
    count.value = 0
  }

  return { count, refresh, clear }
})
