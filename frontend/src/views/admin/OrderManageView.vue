<script setup lang="ts">
/**
 * 订单管理：筛选 + 状态流转（发货/完成/取消）+ 详情
 */
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminGetOrders, adminUpdateOrderStatus } from '@/api/admin'
import { money, datetime, orderStatus, ORDER_STATUS } from '@/utils/format'
import type { Order, OrderStatus } from '@/types'

const orders = ref<Order[]>([])
const total = ref(0)
const loading = ref(true)
const query = ref({ page: 1, size: 10, status: null as string | null, orderNo: '' })

const detailVisible = ref(false)
const currentOrder = ref<Order | null>(null)

async function load() {
  loading.value = true
  try {
    const data = await adminGetOrders(query.value)
    orders.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.value.page = 1
  load()
}

function showDetail(order: Order) {
  currentOrder.value = order
  detailVisible.value = true
}

/** 状态流转：PAID→SHIPPED→COMPLETED；任意→CANCELLED */
async function updateStatus(order: Order, status: OrderStatus) {
  const action = ORDER_STATUS[status].label
  await ElMessageBox.confirm(`确认将订单 ${order.orderNo} 标记为「${action}」？`, '操作确认', { type: 'info' })
  await adminUpdateOrderStatus(order.id, status)
  ElMessage.success(`已${action}`)
  load()
}

onMounted(load)
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <div class="filters">
        <el-input
          v-model="query.orderNo"
          placeholder="订单号"
          clearable
          style="width: 170px"
          @keyup.enter="search"
          @clear="search"
        />
        <el-select
          v-model="query.status"
          placeholder="全部状态"
          clearable
          style="width: 130px"
          @change="search"
        >
          <el-option
            v-for="(v, k) in ORDER_STATUS"
            :key="k"
            :label="v.label"
            :value="k"
          />
        </el-select>
        <el-button type="primary" plain @click="search">
          <el-icon><Search /></el-icon>查询
        </el-button>
      </div>
    </div>

    <el-table :data="orders" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="120" />
      <el-table-column prop="username" label="下单用户" width="110" />
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">{{ row.summary }}</template>
      </el-table-column>
      <el-table-column label="金额" width="110" align="right">
        <template #default="{ row }">
          <span class="price-text">{{ money(row.totalAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="95" align="center">
        <template #default="{ row }">
          <el-tag :type="orderStatus(row.status).type" size="small">
            {{ orderStatus(row.status).label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" width="150">
        <template #default="{ row }">{{ datetime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetail(row)">详情</el-button>
          <el-button v-if="row.status === 'PAID'" link type="warning" @click="updateStatus(row, 'SHIPPED')">
            发货
          </el-button>
          <el-button v-if="row.status === 'SHIPPED'" link type="success" @click="updateStatus(row, 'COMPLETED')">
            完成订单
          </el-button>
          <el-button
            v-if="row.status === 'PENDING_PAYMENT' || row.status === 'PAID'"
            link type="danger"
            @click="updateStatus(row, 'CANCELLED')"
          >取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="load"
      />
    </div>

    <!-- 订单详情 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="640px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="orderStatus(currentOrder.status).type" size="small">
              {{ orderStatus(currentOrder.status).label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下单用户">{{ currentOrder.username }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="price-text">{{ money(currentOrder.totalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ datetime(currentOrder.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ datetime(currentOrder.payTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-table v-if="currentOrder.items?.length" :data="currentOrder.items" size="small" style="margin-top: 16px">
          <el-table-column prop="productName" label="商品" min-width="200" show-overflow-tooltip />
          <el-table-column label="单价" width="100" align="right">
            <template #default="{ row }">{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="70" align="center" />
          <el-table-column label="小计" width="100" align="right">
            <template #default="{ row }">{{ money(row.subtotal) }}</template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="订单项数据在详情接口中返回（当前为列表摘要）" :image-size="60" />
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.filters {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
