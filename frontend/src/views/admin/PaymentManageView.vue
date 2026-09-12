<script setup lang="ts">
/**
 * 支付记录：只读分页查询
 */
import { ref, onMounted } from 'vue'
import { adminGetPayments } from '@/api/admin'
import { money, datetime } from '@/utils/format'
import type { Payment } from '@/types'

const payments = ref<Payment[]>([])
const total = ref(0)
const loading = ref(true)
const query = ref({ page: 1, size: 10, orderNo: '' })

async function load() {
  loading.value = true
  try {
    const data = await adminGetPayments(query.value)
    payments.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.value.page = 1
  load()
}

onMounted(load)
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <el-input
        v-model="query.orderNo"
        placeholder="按订单号筛选"
        clearable
        style="width: 220px"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <el-table :data="payments" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="orderNo" label="订单号" width="120" />
      <el-table-column prop="username" label="支付用户" width="110" />
      <el-table-column label="支付金额" width="120" align="right">
        <template #default="{ row }">
          <span class="price-text">{{ money(row.amount) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="支付方式" width="110" align="center">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.payMethod === 'MOCK' ? '模拟支付' : row.payMethod }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'warning'" size="small">
            {{ row.status === 'SUCCESS' ? '成功' : row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付时间" width="160">
        <template #default="{ row }">{{ datetime(row.payTime) }}</template>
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
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}
</style>
