<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getAdminDashboardApi } from '@/api/common'

echarts.use([
  LineChart,
  PieChart,
  BarChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent,
  CanvasRenderer
])

const data = ref(null)
const loading = ref(false)
const error = ref('')

const trendEl = ref(null)
const statusEl = ref(null)
const priceEl = ref(null)
const merchantEl = ref(null)
const charts = { trend: null, status: null, price: null, merchant: null }

const statusLabels = {
  PAY_WAIT: '待支付',
  PAID: '待发货',
  SHIPPED: '已发货',
  FINISHED: '已完成',
  CANCEL: '已取消'
}

const statusColors = {
  PAY_WAIT: '#c9b6be',
  PAID: '#e3a857',
  SHIPPED: '#7aa6c2',
  FINISHED: '#7ba05b',
  CANCEL: '#b8b8b8'
}

const cards = computed(() => [
  { label: '用户总数', value: data.value?.userCount ?? 0, hint: `顾客 ${data.value?.customerCount ?? 0} 人`, icon: 'User' },
  { label: '商家数', value: data.value?.merchantCount ?? 0, hint: '入驻店铺', icon: 'Shop' },
  { label: '商品数', value: data.value?.productCount ?? 0, hint: '全平台 SPU', icon: 'Goods' },
  { label: '订单总数', value: data.value?.orderCount ?? 0, hint: `今日 ${data.value?.todayOrderCount ?? 0} 单`, icon: 'Tickets' },
  { label: '平台销售额', value: `¥${Number(data.value?.totalSales ?? 0).toFixed(2)}`, hint: '已支付及之后状态', icon: 'Money' }
])

const statusRows = computed(() => {
  const counts = data.value?.statusCounts || {}
  return Object.keys(statusLabels).map((key) => ({
    key,
    label: statusLabels[key],
    color: statusColors[key],
    count: Number(counts[key] ?? 0)
  }))
})

const trendData = computed(() => data.value?.dailyTrend || [])
const priceBandsData = computed(() => {
  const bands = ['99元以下', '100-199元', '200-299元', '300元以上']
  const rows = data.value?.priceBands || []
  return bands.map((name) => ({
    name,
    productCount: Number(rows.find((row) => row.name === name)?.productCount ?? 0)
  }))
})
const merchantData = computed(() => data.value?.merchantSales || [])
const totalOrder = computed(() => Number(data.value?.orderCount ?? 0))

const axisStyle = {
  axisLine: { lineStyle: { color: '#eadfe3' } },
  axisTick: { show: false },
  axisLabel: { color: '#8b7b81', fontSize: 11 }
}

function initChart(key, el, option) {
  if (!el) return
  if (!charts[key]) charts[key] = echarts.init(el)
  charts[key].setOption(option, true)
}

function trendOption() {
  const rows = trendData.value
  const dates = rows.map((row) => (row.date || '').slice(5))
  const orderCounts = rows.map((row) => Number(row.orderCount || 0))
  const sales = rows.map((row) => Number(row.salesAmount || 0))

  return {
    animationDuration: 700,
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255,255,255,.96)',
      borderColor: '#ecd9df',
      textStyle: { color: '#4b3a40', fontSize: 12 },
      formatter(params) {
        const title = params?.[0]?.axisValue || ''
        const lines = [`<div style="font-weight:600;margin-bottom:4px">${title}</div>`]
        params.forEach((param) => {
          const value = param.seriesName === '销售额'
            ? `¥${Number(param.value || 0).toFixed(2)}`
            : `${Number(param.value || 0)} 单`
          lines.push(`${param.marker}${param.seriesName}：${value}`)
        })
        return lines.join('<br/>')
      }
    },
    legend: {
      top: 0,
      right: 4,
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#7d6c72', fontSize: 11 }
    },
    grid: { left: 36, right: 44, top: 36, bottom: 26 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      ...axisStyle,
      axisLabel: { ...axisStyle.axisLabel, margin: 12 }
    },
    yAxis: [
      {
        type: 'value',
        name: '\u200B',
        minInterval: 1,
        splitLine: { lineStyle: { color: '#f3eaed', type: 'dashed' } },
        axisLabel: { color: '#a29298', fontSize: 10 }
      },
      {
        type: 'value',
        name: '\u200B',
        splitLine: { show: false },
        axisLabel: {
          color: '#a29298',
          fontSize: 10,
          formatter: (value) => (value >= 1000 ? `¥${value / 1000}k` : `¥${value}`)
        }
      }
    ],
    series: [
      {
        name: '订单量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: true,
        data: orderCounts,
        lineStyle: { width: 2.5, color: '#d94f72' },
        itemStyle: { color: '#d94f72', borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(217,79,114,.20)' },
            { offset: 1, color: 'rgba(217,79,114,.01)' }
          ])
        },
        emphasis: { focus: 'series' }
      },
      {
        name: '销售额',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        data: sales,
        lineStyle: { width: 1.8, color: '#d9a441', type: 'dashed' },
        itemStyle: { color: '#d9a441', borderColor: '#fff', borderWidth: 2 },
        emphasis: { focus: 'series' }
      }
    ]
  }
}

function statusOption() {
  const rows = statusRows.value
  return {
    animationDuration: 700,
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255,255,255,.96)',
      borderColor: '#ecd9df',
      textStyle: { color: '#4b3a40', fontSize: 12 },
      formatter: (param) => `${param.marker}${param.name}<br/>${param.value} 单 · ${param.percent}%`
    },
    legend: {
      bottom: 0,
      left: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 12,
      textStyle: { color: '#7d6c72', fontSize: 11 }
    },
    title: {
      text: String(totalOrder.value),
      subtext: '订单总数',
      left: 'center',
      top: '34%',
      textStyle: { color: '#4b3a40', fontSize: 24, fontWeight: 700 },
      subtextStyle: { color: '#a29298', fontSize: 11 }
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['46%', '70%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 2, borderRadius: 6 },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 6 },
        data: rows.map((row) => ({
          name: row.label,
          value: row.count,
          itemStyle: { color: row.color }
        }))
      }
    ]
  }
}

function priceOption() {
  const rows = [...priceBandsData.value].reverse()
  const values = rows.map((row) => Number(row.productCount || 0))
  const maxValue = Math.max(1, ...values)
  return {
    animationDuration: 700,
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255,255,255,.96)',
      borderColor: '#ecd9df',
      textStyle: { color: '#4b3a40', fontSize: 12 },
      formatter: (params) => {
        const item = params?.[0]
        return `${item.marker}${item.name}<br/>在售商品 ${item.value} 件`
      }
    },
    grid: { left: 78, right: 36, top: 8, bottom: 8 },
    xAxis: {
      type: 'value',
      max: maxValue + 1,
      minInterval: 1,
      ...axisStyle,
      splitLine: { show: false }
    },
    yAxis: {
      type: 'category',
      data: rows.map((row) => row.name),
      ...axisStyle,
      axisLabel: { color: '#6e5c63', fontSize: 11, overflow: 'truncate', width: 66 }
    },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 13,
        showBackground: true,
        backgroundStyle: { color: '#fbf4f6', borderRadius: 7 },
        itemStyle: {
          borderRadius: [0, 7, 7, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#f4b7c8' },
            { offset: 1, color: '#d94f72' }
          ])
        },
        label: {
          show: true,
          position: 'right',
          color: '#a29298',
          fontSize: 11
        }
      }
    ]
  }
}

function merchantOption() {
  const rows = [...merchantData.value].reverse()
  const values = rows.map((row) => Number(row.salesAmount || 0))
  const maxValue = Math.max(1, ...values)
  return {
    animationDuration: 700,
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255,255,255,.96)',
      borderColor: '#ecd9df',
      textStyle: { color: '#4b3a40', fontSize: 12 },
      formatter(params) {
        const index = params?.[0]?.dataIndex ?? 0
        const row = rows[index] || {}
        return `${params[0].marker}${row.shopName || ''}<br/>成交额 ¥${Number(row.salesAmount || 0).toFixed(2)}<br/>成交订单 ${row.orderCount || 0} 单`
      }
    },
    grid: { left: 82, right: 60, top: 8, bottom: 8 },
    xAxis: {
      type: 'value',
      max: maxValue * 1.15,
      ...axisStyle,
      axisLabel: {
        color: '#a29298',
        fontSize: 10,
        formatter: (value) => (value >= 1000 ? `¥${value / 1000}k` : `¥${value}`)
      },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'category',
      data: rows.map((row) => row.shopName),
      ...axisStyle,
      axisLabel: { color: '#6e5c63', fontSize: 11, overflow: 'truncate', width: 72 }
    },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 14,
        showBackground: true,
        backgroundStyle: { color: '#fbf4f6', borderRadius: 7 },
        itemStyle: {
          borderRadius: [0, 7, 7, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#f7d8a8' },
            { offset: 1, color: '#d9a441' }
          ])
        },
        label: {
          show: true,
          position: 'right',
          color: '#8b7b81',
          fontSize: 11,
          formatter: (params) => `¥${Number(params.value || 0).toFixed(0)}`
        }
      }
    ]
  }
}

function renderCharts() {
  initChart('trend', trendEl.value, trendOption())
  initChart('status', statusEl.value, statusOption())
  initChart('price', priceEl.value, priceOption())
  initChart('merchant', merchantEl.value, merchantOption())
}

function resizeCharts() {
  Object.values(charts).forEach((chart) => chart?.resize())
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getAdminDashboardApi()
    data.value = res.data
    await nextTick()
    renderCharts()
  } catch {
    error.value = '看板加载失败，请确认使用管理员账号登录且后端正常运行'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  load()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  Object.values(charts).forEach((chart) => chart?.dispose())
})
</script>

<template>
  <div class="dashboard">
    <el-alert v-if="error" type="warning" :closable="false" show-icon class="mb-16">
      <template #title>{{ error }}</template>
      <el-button link type="primary" @click="load">重试</el-button>
    </el-alert>

    <div class="welcome">
      <div>
        <h2>平台总览</h2>
        <p class="muted">全平台经营数据与结构分布，来自 /admin/dashboard</p>
      </div>
      <el-button :loading="loading" @click="load">刷新数据</el-button>
    </div>

    <div class="stat-grid mt-24">
      <div v-for="card in cards" :key="card.label" class="stat-card">
        <div class="stat-top">
          <span class="stat-label">{{ card.label }}</span>
          <el-icon class="stat-icon"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-value">{{ card.value }}</div>
        <div class="stat-hint">{{ card.hint }}</div>
      </div>
    </div>

    <section class="charts-grid">
      <div class="chart-card chart-wide">
        <div class="block-head">
          <div>
            <h3>近 7 日订单趋势</h3>
            <span class="muted">订单量与成交额双轴对比</span>
          </div>
          <span class="block-tip">成交额仅统计已支付及之后状态</span>
        </div>
        <div ref="trendEl" class="chart chart-trend"></div>
      </div>

      <div class="chart-card chart-status">
        <div class="block-head">
          <div>
            <h3>订单状态分布</h3>
            <span class="muted">当前全平台订单结构</span>
          </div>
        </div>
        <div ref="statusEl" class="chart chart-status-pie"></div>
      </div>

      <div class="chart-card chart-half">
        <div class="block-head">
          <div>
            <h3>商品价格带分布</h3>
            <span class="muted">在售 SPU 按最低售价归档</span>
          </div>
        </div>
        <div ref="priceEl" class="chart chart-bar"></div>
      </div>

      <div class="chart-card chart-half">
        <div class="block-head">
          <div>
            <h3>商家成交排行</h3>
            <span class="muted">已支付及之后状态的店铺成交额</span>
          </div>
        </div>
        <div ref="merchantEl" class="chart chart-bar"></div>
      </div>
    </section>

    <div class="flow-note">
      <el-icon><InfoFilled /></el-icon>
      <span>订单状态机：待支付 → 待发货 → 已发货 → 已完成 / 已取消；看板数据随订单与商品变更实时刷新。</span>
    </div>
  </div>
</template>

<style scoped>
.mb-16 {
  margin-bottom: 16px;
}

.mt-8 {
  margin-top: 8px;
}

.welcome {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

h2 {
  margin: 0;
  font-size: 20px;
}

.welcome p {
  margin: 6px 0 0;
  font-size: 12px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 17px 18px;
  min-height: 132px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  box-shadow: var(--flower-shadow);
}

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.stat-label {
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.stat-icon {
  color: var(--flower-primary);
  background: var(--flower-primary-light);
  border-radius: 10px;
  padding: 6px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
}

.stat-hint {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(12, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.chart-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 18px 18px 12px;
  box-shadow: var(--flower-shadow);
  min-width: 0;
}

.chart-wide {
  grid-column: span 8;
}

.chart-status {
  grid-column: span 4;
}

.chart-half {
  grid-column: span 6;
}

.block-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

h3 {
  margin: 0;
  font-size: 15px;
}

.block-head .muted {
  display: block;
  margin-top: 4px;
  font-size: 11.5px;
}

.block-tip {
  flex-shrink: 0;
  margin-top: 2px;
  font-size: 11px;
  color: var(--flower-text-secondary);
}

.chart {
  width: 100%;
}

.chart-trend {
  height: 274px;
}

.chart-status-pie {
  height: 274px;
}

.chart-bar {
  height: 242px;
}

.chart-bar.is-price {
  height: 220px;
}

.flow-note {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-top: 16px;
  padding: 10px 14px;
  border: 1px dashed var(--flower-border);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .chart-wide,
  .chart-status,
  .chart-half {
    grid-column: span 12;
  }
}
</style>
