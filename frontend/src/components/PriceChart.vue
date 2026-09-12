<script setup lang="ts">
/**
 * 历史价格 ECharts 折线图（多平台趋势）
 */
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import * as echarts from 'echarts'
import type { PlatformSeries } from '@/types'

const props = defineProps<{
  series: PlatformSeries[]
  height?: string
}>()

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

function render() {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  const colors = ['#2563eb', '#e1251b', '#00b578', '#ff8800', '#8400ff']
  chart.clear()
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      valueFormatter: (v: any) => `¥${Number(v).toFixed(2)}`,
    },
    legend: {
      data: props.series.map((s) => s.platformName),
      bottom: 0,
    },
    grid: { left: 60, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.series[0]?.points.map((p) => p.capturedAt.slice(0, 10)) || [],
      axisLabel: { color: '#86909c' },
    },
    yAxis: {
      type: 'value',
      scale: true,
      axisLabel: {
        color: '#86909c',
        formatter: (v: number) => `¥${v}`,
      },
      splitLine: { lineStyle: { color: '#f0f1f3' } },
    },
    series: props.series.map((s, i) => ({
      name: s.platformName,
      type: 'line' as const,
      smooth: true,
      symbol: 'none',
      showSymbol: false,
      lineStyle: { width: 2 },
      itemStyle: { color: colors[i % colors.length] },
      data: s.points.map((p) => Number(p.finalPrice)),
    })),
  })
}

function handleResize() {
  chart?.resize()
}

onMounted(() => {
  render()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})

watch(() => props.series, render, { deep: true })
</script>

<template>
  <div ref="chartRef" :style="{ width: '100%', height: height || '360px' }"></div>
</template>
