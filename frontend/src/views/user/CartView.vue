<script setup lang="ts">
/**
 * 购物车页：商品列表 + 数量调整 + 勾选 + 合计结算
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCart, updateCartItem, removeCartItem } from '@/api/cart'
import { createOrder } from '@/api/order'
import { useCartStore } from '@/stores/cart'
import { money } from '@/utils/format'
import type { CartVO } from '@/types'

const router = useRouter()
const cartStore = useCartStore()

const cart = ref<CartVO | null>(null)
const loading = ref(true)
const submitting = ref(false)

async function load() {
  loading.value = true
  try {
    cart.value = await getCart()
  } finally {
    loading.value = false
  }
}

async function toggleSelected(itemId: number, selected: boolean) {
  cart.value = await updateCartItem(itemId, { selected: selected ? 1 : 0 })
}

async function changeQuantity(itemId: number, quantity: number) {
  cart.value = await updateCartItem(itemId, { quantity })
  cartStore.refresh()
}

async function removeItem(itemId: number, name: string) {
  await ElMessageBox.confirm(`确定将「${name}」移出购物车？`, '提示', { type: 'warning' })
  cart.value = await removeCartItem(itemId)
  cartStore.refresh()
}

async function checkout() {
  if (!cart.value?.selectedQuantity) {
    ElMessage.warning('请先勾选要结算的商品')
    return
  }
  submitting.value = true
  try {
    const orderId = await createOrder({ fromCart: true })
    ElMessage.success('下单成功')
    cartStore.refresh()
    router.push(`/orders/${orderId}`)
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page-container">
    <div class="app-card" v-loading="loading">
      <div class="card-title"><el-icon><ShoppingCart /></el-icon>我的购物车</div>

      <template v-if="cart && cart.items.length > 0">
        <el-table :data="cart.items" style="width: 100%">
          <el-table-column width="50">
            <template #default="{ row }">
              <el-checkbox
                :model-value="row.selected"
                @change="(v: any) => toggleSelected(row.id, !!v)"
              />
            </template>
          </el-table-column>
          <el-table-column label="商品" min-width="280">
            <template #default="{ row }">
              <div class="product-cell" @click="router.push(`/product/${row.productId}`)">
                <img :src="row.image || ''" class="thumb" />
                <span class="p-name">{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="110" align="right">
            <template #default="{ row }">{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="170" align="center">
            <template #default="{ row }">
              <el-input-number
                :model-value="row.quantity"
                :min="1"
                :max="row.stock"
                size="small"
                @change="(v: any) => changeQuantity(row.id, v)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120" align="right">
            <template #default="{ row }">
              <span class="price-text">{{ money(row.subtotal) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row }">
              <el-button link type="danger" @click="removeItem(row.id, row.productName)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 结算栏 -->
        <div class="checkout-bar">
          <div class="stat">
            共 <b>{{ cart.totalQuantity }}</b> 件，已选
            <b>{{ cart.selectedQuantity }}</b> 件
          </div>
          <div class="amount">
            合计：<span class="total-price">{{ money(cart.selectedAmount) }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            :disabled="!cart.selectedQuantity"
            :loading="submitting"
            @click="checkout"
          >
            去结算
          </el-button>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="购物车是空的，去逛逛吧">
        <el-button type="primary" @click="router.push('/')">去购物</el-button>
      </el-empty>
    </div>
  </div>
</template>

<style scoped>
.card-title {
  margin-bottom: 16px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
  background: #f7f8fa;
  flex-shrink: 0;
}

.p-name {
  font-size: 14px;
  color: #1f2329;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.p-name:hover {
  color: #2563eb;
}

.checkout-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 24px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f1f3;
  flex-wrap: wrap;
}

.stat {
  color: #86909c;
  font-size: 14px;
}

.stat b {
  color: #2563eb;
}

.total-price {
  color: #e1251b;
  font-size: 24px;
  font-weight: 700;
}

.amount {
  font-size: 14px;
  color: #4e5969;
}
</style>
