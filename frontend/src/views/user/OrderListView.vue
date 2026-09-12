<script setup lang="ts">
/**
 * 我的订单列表：状态筛选 + 支付/取消操作
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, payOrder, cancelOrder } from '@/api/order'
import { money, datetime, orderStatus } from '@/utils/format'
import type { Order, OrderStatus } from '@/types'

const router = useRouter()
const orders = ref<Order[]>([])
const total = ref(0)
const loading = ref(true)
const statusFilter = ref<OrderStatus | ''>('')

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待支付', value: 'PENDING_PAYMENT' },
  { label: '已支付', value: 'PAID' },
  { label: '已发货', value: 'SHIPPED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' },
]

const query = ref({ page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const data = await getMyOrders({
      page: query.value.page,
      size: query.value.size,
      status: statusFilter.value || null,
    })
    orders.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function handlePay(order: Order) {
  await ElMessageBox.confirm(
    `模拟支付 ${money(order.totalAmount)}，确认支付？`,
    '模拟支付',
    { confirmButtonText: '确认支付', type: 'info' },
  )
  await payOrder(order.id)
  ElMessage.success('支付成功')
  load()
}

async function handleCancel(order: Order) {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await cancelOrder(order.id)
  ElMessage.success('订单已取消')
  load()
}

function filterChange() {
  query.value.page = 1
  load()
}

onMounted(load)
</script>

<template>
  <div class="page-container">
    <div class="app-card">
      <div class="header-row">
        <div class="card-title"><el-icon><List /></el-icon>我的订单</div>
        <el-radio-group v-model="statusFilter" @change="filterChange">
          <el-radio-button v-for="s in statusOptions" :key="s.value" :value="s.value">
            {{ s.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <el-table :data="orders" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="130" />
        <el-table-column label="商品" min-width="260">
          <template #default="{ row }">
            <div class="product-cell" @click="router.push(`/orders/${row.id}`)">
              <img :src="row.firstImage || ''" class="thumb" />
              <div>
                <div class="p-name">{{ row.summary }}</div>
                <div class="p-count">共 {{ row.itemCount }} 件</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <span class="price-text">{{ money(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="orderStatus(row.status).type" effect="light">
              {{ orderStatus(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="150">
          <template #default="{ row }">{{ datetime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING_PAYMENT'"
              type="primary"
              size="small"
              @click="handlePay(row)"
            >去支付</el-button>
            <el-button
              v-if="row.status === 'PENDING_PAYMENT'"
              size="small"
              @click="handleCancel(row)"
            >取消</el-button>
            <el-button v-else link type="primary" @click="router.push(`/orders/${row.id}`)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="prev, pager, next, total"
          background
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.card-title {
  margin-bottom: 0;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.thumb {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
  background: #f7f8fa;
  flex-shrink: 0;
}

.p-name {
  font-size: 14px;
  color: #1f2329;
}

.p-name:hover {
  color: #2563eb;
}

.p-count {
  font-size: 12px;
  color: #86909c;
  margin-top: 4px;
}
</style>
