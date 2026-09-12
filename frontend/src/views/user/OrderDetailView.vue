<script setup lang="ts">
/**
 * 订单详情：订单信息 + 商品明细 + 支付/取消操作
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, payOrder, cancelOrder } from '@/api/order'
import { money, datetime, orderStatus } from '@/utils/format'
import type { Order } from '@/types'

const route = useRoute()
const router = useRouter()
const orderId = Number(route.params.id)

const order = ref<Order | null>(null)
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    order.value = await getOrderDetail(orderId)
  } finally {
    loading.value = false
  }
}

async function handlePay() {
  if (!order.value) return
  await ElMessageBox.confirm(
    `模拟支付 ${money(order.value.totalAmount)}，确认支付？`,
    '模拟支付',
    { confirmButtonText: '确认支付', type: 'info' },
  )
  await payOrder(orderId)
  ElMessage.success('支付成功')
  load()
}

async function handleCancel() {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await cancelOrder(orderId)
  ElMessage.success('订单已取消')
  load()
}

onMounted(load)
</script>

<template>
  <div class="page-container" v-loading="loading">
    <template v-if="order">
      <!-- 状态卡 -->
      <div class="app-card status-card">
        <div class="left">
          <el-tag :type="orderStatus(order.status).type" size="large" effect="light">
            {{ orderStatus(order.status).label }}
          </el-tag>
          <div class="order-meta">
            <span>订单号：{{ order.orderNo }}</span>
            <span>下单时间：{{ datetime(order.createdAt) }}</span>
            <span v-if="order.payTime">支付时间：{{ datetime(order.payTime) }}</span>
          </div>
        </div>
        <div class="actions">
          <template v-if="order.status === 'PENDING_PAYMENT'">
            <el-button type="primary" size="large" @click="handlePay">立即支付（模拟）</el-button>
            <el-button size="large" @click="handleCancel">取消订单</el-button>
          </template>
          <el-button size="large" @click="router.push('/orders')">返回列表</el-button>
        </div>
      </div>

      <!-- 商品明细 -->
      <div class="app-card">
        <div class="card-title"><el-icon><Goods /></el-icon>商品清单</div>
        <el-table :data="order.items || []" style="width: 100%">
          <el-table-column label="商品" min-width="300">
            <template #default="{ row }">
              <div class="product-cell" @click="router.push(`/product/${row.productId}`)">
                <img :src="row.image || ''" class="thumb" />
                <span class="p-name">{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120" align="right">
            <template #default="{ row }">{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="100" align="center">
            <template #default="{ row }">× {{ row.quantity }}</template>
          </el-table-column>
          <el-table-column label="小计" width="130" align="right">
            <template #default="{ row }">
              <span class="price-text">{{ money(row.subtotal) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <div class="total-row">
          <span>订单总额：</span>
          <span class="total-price">{{ money(order.totalAmount) }}</span>
        </div>
      </div>

      <!-- 备注 -->
      <div class="app-card" v-if="order.remark">
        <div class="card-title"><el-icon><ChatDotSquare /></el-icon>订单备注</div>
        <p class="remark">{{ order.remark }}</p>
      </div>
    </template>
    <el-empty v-else-if="!loading" description="订单不存在" />
  </div>
</template>

<style scoped>
.status-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 16px;
}

.left {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-meta {
  display: flex;
  gap: 20px;
  color: #86909c;
  font-size: 13px;
  flex-wrap: wrap;
}

.app-card {
  margin-bottom: 16px;
}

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
}

.p-name {
  font-size: 14px;
}

.p-name:hover {
  color: #2563eb;
}

.total-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  padding-top: 16px;
  font-size: 14px;
  color: #4e5969;
}

.total-price {
  color: #e1251b;
  font-size: 24px;
  font-weight: 700;
}

.remark {
  color: #4e5969;
  line-height: 1.7;
  font-size: 14px;
}
</style>
