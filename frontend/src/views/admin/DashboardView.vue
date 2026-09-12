<script setup lang="ts">
/**
 * 数据看板：统计卡片 + 近30天销售趋势 + 订单状态分布 + 热销 TOP
 */
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { adminGetDashboard } from '@/api/admin'
import { money } from '@/utils/format'
import type { Dashboard } from '@/types'

const stats = ref<Dashboard | null>(null)
const loading = ref(true)

const trendRef = ref<HTMLDivElement>()
const statusRef = ref<HTMLDivElement>()
const topRef = ref<HTMLDivElement>()
let charts: echarts.ECharts[] = []

async function load() {
  loading.value = true
  try {
    stats.value = await adminGetDashboard()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function renderCharts() {
  if (!stats.value) return
  charts.forEach((c) => c.dispose())
  charts = []

  // 销售趋势（柱状+折线组合）
  if (trendRef.value) {
    const chart = echarts.init(trendRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['销售额', '订单量'], bottom: 0 },
      grid: { left: 70, right: 60, top: 20, bottom: 40 },
      xAxis: {
        type: 'category',
        data: stats.value.salesTrend.map((t) => t.date.slice(5)),
        axisLabel: { color: '#86909c' },
      },
      yAxis: [
        {
          type: 'value',
          name: '销售额(元)',
          axisLabel: { color: '#86909c', formatter: (v: number) => (v >= 1000 ? `${v / 1000}k` : v) },
          splitLine: { lineStyle: { color: '#f0f1f3' } },
        },
        {
          type: 'value',
          name: '订单量',
          axisLabel: { color: '#86909c' },
          splitLine: { show: false },
        },
      ],
      series: [
        {
          name: '销售额',
          type: 'bar',
          barMaxWidth: 18,
          itemStyle: { color: '#2563eb', borderRadius: [4, 4, 0, 0] },
          data: stats.value.salesTrend.map((t) => Number(t.amount)),
        },
        {
          name: '订单量',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          itemStyle: { color: '#00b578' },
          data: stats.value.salesTrend.map((t) => t.orders),
        },
      ],
    })
  }

  // 订单状态分布（环形饼图）
  if (statusRef.value) {
    const chart = echarts.init(statusRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, icon: 'circle' },
      series: [
        {
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['50%', '45%'],
          label: { show: false },
          data: stats.value.orderStatus.map((s) => ({ name: s.name, value: s.value })),
        },
      ],
    })
  }

  // 热销 TOP（横向条形图）
  if (topRef.value) {
    const chart = echarts.init(topRef.value)
    charts.push(chart)
    const top = [...stats.value.topProducts].reverse()
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 140, right: 40, top: 10, bottom: 20 },
      xAxis: { type: 'value', axisLabel: { color: '#86909c' }, splitLine: { lineStyle: { color: '#f0f1f3' } } },
      yAxis: {
        type: 'category',
        data: top.map((p) => (p.name.length > 10 ? p.name.slice(0, 10) + '…' : p.name)),
        axisLabel: { color: '#4e5969' },
      },
      series: [
        {
          type: 'bar',
          barMaxWidth: 16,
          itemStyle: { color: '#2563eb', borderRadius: [0, 4, 4, 0] },
          label: { show: true, position: 'right', color: '#86909c' },
          data: top.map((p) => p.sales),
        },
      ],
    })
  }
}

function handleResize() {
  charts.forEach((c) => c.resize())
}

onMounted(async () => {
  await load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach((c) => c.dispose())
})
</script>

<template>
  <div v-loading="loading">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon sales"><el-icon><Coin /></el-icon></div>
        <div>
          <div class="stat-label">总销售额</div>
          <div class="stat-value">{{ money(stats?.totalSales ?? 0) }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orders"><el-icon><List /></el-icon></div>
        <div>
          <div class="stat-label">总订单量</div>
          <div class="stat-value">{{ stats?.totalOrders ?? 0 }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon users"><el-icon><User /></el-icon></div>
        <div>
          <div class="stat-label">总用户量</div>
          <div class="stat-value">{{ stats?.totalUsers ?? 0 }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon products"><el-icon><Goods /></el-icon></div>
        <div>
          <div class="stat-label">总商品量</div>
          <div class="stat-value">{{ stats?.totalProducts ?? 0 }}</div>
        </div>
      </div>
    </div>

    <!-- 销售趋势 -->
    <div class="app-card">
      <div class="card-title"><el-icon><TrendCharts /></el-icon>近 30 天销售趋势</div>
      <div ref="trendRef" style="width: 100%; height: 340px"></div>
    </div>

    <div class="chart-row">
      <div class="app-card half">
        <div class="card-title"><el-icon><PieChart /></el-icon>订单状态分布</div>
        <div ref="statusRef" style="width: 100%; height: 300px"></div>
      </div>
      <div class="app-card half">
        <div class="card-title"><el-icon><Rank /></el-icon>热销商品 TOP</div>
        <div ref="topRef" style="width: 100%; height: 300px"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-icon.sales { background: #e1251b; }
.stat-icon.orders { background: #2563eb; }
.stat-icon.users { background: #00b578; }
.stat-icon.products { background: #ff8800; }

.stat-label {
  color: #86909c;
  font-size: 13px;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2329;
}

.app-card {
  margin-bottom: 16px;
}

.card-title {
  margin-bottom: 12px;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-row .app-card {
  margin-bottom: 16px;
}

@media (max-width: 1024px) {
  .stat-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  .chart-row {
    grid-template-columns: 1fr;
  }
}
</style>
