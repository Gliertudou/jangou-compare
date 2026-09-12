<script setup lang="ts">
/**
 * 比价详情页：
 * - 多平台价格表格（到手价升序，标记最低价）
 * - 历史价格 ECharts 折线图（30/90/180 天切换）
 * - 降价提醒设置
 */
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getProductDetail, getProductPrices, getProductHistory,
} from '@/api/product'
import { setPriceAlert, getMyAlerts } from '@/api/alert'
import { useUserStore } from '@/stores/user'
import { money, datetime } from '@/utils/format'
import PriceChart from '@/components/PriceChart.vue'
import type { Product, PlatformPrice, PlatformSeries, PriceAlert } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const productId = Number(route.params.productId)

const product = ref<Product | null>(null)
const prices = ref<PlatformPrice[]>([])
const series = ref<PlatformSeries[]>([])
const myAlert = ref<PriceAlert | null>(null)
const days = ref(30)
const loading = ref(true)

/* ---- 降价提醒对话框 ---- */
const alertDialogVisible = ref(false)
const alertForm = ref({ platformId: null as number | null, targetPrice: '' })

const lowestPrice = computed(() => prices.value.find((p) => p.lowest))

async function loadBase() {
  const [p, list] = await Promise.all([
    getProductDetail(productId),
    getProductPrices(productId),
  ])
  product.value = p
  prices.value = list
}

async function loadHistory() {
  series.value = await getProductHistory(productId, days.value)
}

async function loadMyAlert() {
  if (!userStore.isLoggedIn) return
  try {
    const list = await getMyAlerts(productId)
    myAlert.value = list[0] || null
  } catch { /* 忽略 */ }
}

function openAlertDialog() {
  if (!userStore.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  // 预填：当前最低到手价
  alertForm.value = {
    platformId: myAlert.value?.platformId ?? null,
    targetPrice: myAlert.value?.targetPrice
      ? String(myAlert.value.targetPrice)
      : lowestPrice.value ? String(Math.floor(lowestPrice.value.finalPrice)) : '',
  }
  alertDialogVisible.value = true
}

async function submitAlert() {
  const target = Number(alertForm.value.targetPrice)
  if (!target || target <= 0) {
    ElMessage.warning('请输入有效的目标价')
    return
  }
  await setPriceAlert({
    productId,
    platformId: alertForm.value.platformId,
    targetPrice: target,
  })
  ElMessage.success('降价提醒已设置，价格达到目标价时将通知你')
  alertDialogVisible.value = false
  loadMyAlert()
}

function openUrl(url: string | null) {
  if (url) window.open(url, '_blank')
}

onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([loadBase(), loadHistory(), loadMyAlert()])
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page-container" v-loading="loading">
    <!-- 商品概要 -->
    <div class="app-card summary-card" v-if="product">
      <img class="summary-img" :src="product.image || ''" @click="router.push(`/product/${product.id}`)" />
      <div class="summary-info">
        <h1 class="name" @click="router.push(`/product/${product.id}`)">{{ product.name }}</h1>
        <div class="lowest-block" v-if="lowestPrice">
          <div class="lowest-price-line">
            <span class="lowest-tag">最低到手价</span>
            <span class="lowest-value">{{ money(lowestPrice.finalPrice) }}</span>
            <span class="platform-pill" :style="{ background: lowestPrice.platformLogo || '#2563eb' }">
              {{ lowestPrice.platformName }}
            </span>
            <span class="update-time">更新于 {{ datetime(lowestPrice.updateTime) }}</span>
          </div>
          <div class="lowest-calc">
            = 当前价 {{ money(lowestPrice.currentPrice) }} + 运费 {{ money(lowestPrice.shippingFee) }} - 优惠 {{ money(lowestPrice.couponAmount) }}
          </div>
        </div>
      </div>
      <div class="summary-actions">
        <el-button type="primary" size="large" round @click="openAlertDialog">
          <el-icon><Bell /></el-icon>&nbsp;{{ myAlert ? '已设提醒，点击修改' : '设置降价提醒' }}
        </el-button>
        <div v-if="myAlert" class="current-alert">
          目标价 <b>{{ money(myAlert.targetPrice) }}</b>
          <span v-if="myAlert.platformName">（{{ myAlert.platformName }}）</span>
          <span v-else>（任一平台）</span>
        </div>
      </div>
    </div>

    <!-- 多平台价格表 -->
    <div class="app-card">
      <div class="card-title"><el-icon><Grid /></el-icon>多平台价格（{{ prices.length }} 个平台）</div>
      <el-table :data="prices" style="width: 100%">
        <el-table-column label="平台" width="160">
          <template #default="{ row }">
            <span class="platform-pill" :style="{ background: row.platformLogo || '#2563eb' }">
              {{ row.platformName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="platformProductName" label="商品名" min-width="220" show-overflow-tooltip />
        <el-table-column label="当前价" width="110" align="right">
          <template #default="{ row }">{{ money(row.currentPrice) }}</template>
        </el-table-column>
        <el-table-column label="运费" width="90" align="right">
          <template #default="{ row }">{{ row.shippingFee > 0 ? money(row.shippingFee) : '包邮' }}</template>
        </el-table-column>
        <el-table-column label="优惠" width="100" align="right">
          <template #default="{ row }">
            <span v-if="row.couponAmount > 0" class="coupon">-{{ money(row.couponAmount) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="到手价" width="130" align="right" sortable :sort-by="'finalPrice'">
          <template #default="{ row }">
            <span class="final-price" :class="{ lowest: row.lowest }">{{ money(row.finalPrice) }}</span>
            <el-tag v-if="row.lowest" type="danger" size="small" class="lowest-badge">最低价</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="150">
          <template #default="{ row }">{{ datetime(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openUrl(row.url)">去看看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 历史价格趋势 -->
    <div class="app-card">
      <div class="chart-header">
        <div class="card-title"><el-icon><TrendCharts /></el-icon>历史价格趋势</div>
        <el-radio-group v-model="days" @change="loadHistory">
          <el-radio-button :value="30">近 30 天</el-radio-button>
          <el-radio-button :value="90">近 90 天</el-radio-button>
          <el-radio-button :value="180">近 180 天</el-radio-button>
        </el-radio-group>
      </div>
      <PriceChart :series="series" height="380px" />
      <p class="chart-tip">数据来自定时采集任务（模拟），到手价 = 当前价 + 运费 - 优惠</p>
    </div>

    <!-- 设置降价提醒对话框 -->
    <el-dialog v-model="alertDialogVisible" title="设置降价提醒" width="420px">
      <el-form label-width="90px">
        <el-form-item label="提醒平台">
          <el-select v-model="alertForm.platformId" placeholder="任一平台（推荐）" clearable style="width: 100%">
            <el-option
              v-for="p in prices"
              :key="p.platformId"
              :label="p.platformName"
              :value="p.platformId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="目标价（¥）">
          <el-input-number
            v-model="alertForm.targetPrice"
            :min="0.01"
            :precision="2"
            :controls="false"
            placeholder="到手价低于该价格时通知"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <p class="dialog-tip">
        采集任务更新价格后，若到手价 ≤ 目标价，将向你发送站内通知（同一提醒不重复通知）。
      </p>
      <template #footer>
        <el-button @click="alertDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAlert">保存提醒</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.summary-card {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  align-items: center;
}

.summary-img {
  width: 110px;
  height: 110px;
  border-radius: 10px;
  object-fit: cover;
  background: #f7f8fa;
  cursor: pointer;
  flex-shrink: 0;
}

.summary-info {
  flex: 1;
}

.name {
  font-size: 20px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 14px;
  cursor: pointer;
}

.name:hover {
  color: #2563eb;
}

.lowest-block {
  background: linear-gradient(135deg, #fff5f4, #fff);
  border: 1px solid #ffe3e0;
  border-radius: 10px;
  padding: 12px 16px;
}

.lowest-price-line {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.lowest-tag {
  background: #e1251b;
  color: #fff;
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 20px;
}

.lowest-value {
  color: #e1251b;
  font-size: 26px;
  font-weight: 700;
}

.platform-pill {
  color: #fff;
  font-size: 12px;
  padding: 3px 12px;
  border-radius: 20px;
}

.update-time {
  color: #86909c;
  font-size: 12px;
}

.lowest-calc {
  color: #86909c;
  font-size: 12px;
  margin-top: 6px;
}

.summary-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}

.current-alert {
  font-size: 13px;
  color: #86909c;
}

.current-alert b {
  color: #e1251b;
}

.app-card {
  margin-bottom: 16px;
}

.card-title {
  margin-bottom: 16px;
}

.coupon {
  color: #e1251b;
}

.final-price {
  font-weight: 600;
  color: #1f2329;
  font-size: 15px;
}

.final-price.lowest {
  color: #e1251b;
  font-size: 17px;
  font-weight: 700;
}

.lowest-badge {
  margin-left: 6px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  flex-wrap: wrap;
  gap: 12px;
}

.chart-tip {
  color: #86909c;
  font-size: 12px;
  text-align: center;
  margin-top: 8px;
}

.dialog-tip {
  color: #86909c;
  font-size: 12px;
  line-height: 1.6;
  background: #f7f8fa;
  border-radius: 8px;
  padding: 10px 12px;
}

@media (max-width: 768px) {
  .summary-card {
    flex-direction: column;
    align-items: flex-start;
  }
  .summary-actions {
    align-items: flex-start;
  }
}
</style>
