<template>
  <div class="screen-wrap">
    <header class="screen-header">
      <span class="screen-title">智维电脑商城 · 数据大屏</span>
      <span class="screen-time">{{ now }}</span>
      <el-button type="primary" link class="back-btn" @click="$router.push('/admin/stats')">返回数据统计</el-button>
    </header>
    <div class="screen-body">
      <aside class="screen-left">
        <div class="panel-title">平台总览</div>
        <div class="kpi-item kpi-users"><span class="kpi-label">用户总数</span><span class="kpi-value">{{ overview.totalUsers ?? 0 }}</span></div>
        <div class="kpi-item kpi-products"><span class="kpi-label">商品总数</span><span class="kpi-value">{{ overview.totalProducts ?? 0 }}</span></div>
        <div class="kpi-item kpi-orders"><span class="kpi-label">订单总数</span><span class="kpi-value">{{ overview.totalOrders ?? 0 }}</span></div>
        <div class="kpi-item kpi-sales"><span class="kpi-label">销售总额</span><span class="kpi-value">¥{{ overview.totalSales ?? 0 }}</span></div>
      </aside>
      <main class="screen-main">
        <div class="row row1">
          <div class="chart-box">
            <div class="chart-title">订单趋势</div>
            <div ref="orderTrendRef" class="chart-inner"></div>
          </div>
          <div class="cards-box">
            <div class="card-title">近30日动态</div>
            <div class="mini-cards">
              <div class="mini-card"><span class="mini-val">{{ overview.totalOrders ?? 0 }}</span><span class="mini-label">订单</span></div>
              <div class="mini-card"><span class="mini-val">{{ overview.totalUsers ?? 0 }}</span><span class="mini-label">用户</span></div>
              <div class="mini-card"><span class="mini-val">{{ overview.totalProducts ?? 0 }}</span><span class="mini-label">商品</span></div>
            </div>
          </div>
          <div class="chart-box">
            <div class="chart-title">销售额趋势</div>
            <div ref="salesTrendRef" class="chart-inner"></div>
          </div>
        </div>
        <div class="row row2">
          <div class="chart-box wide">
            <div class="chart-title">近30日订单量</div>
            <div ref="orderBarRef" class="chart-inner"></div>
          </div>
          <div class="chart-box">
            <div class="chart-title">销售占比（近7日）</div>
            <div ref="pieRef" class="chart-inner"></div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const now = ref('')
const overview = ref<Record<string, any>>({})
const trendData = ref<any[]>([])
const orderTrendRef = ref<HTMLElement | null>(null)
const salesTrendRef = ref<HTMLElement | null>(null)
const orderBarRef = ref<HTMLElement | null>(null)
const pieRef = ref<HTMLElement | null>(null)
let orderTrendChart: any = null
let salesTrendChart: any = null
let orderBarChart: any = null
let pieChart: any = null
let timer: any = null

function updateTime() {
  const d = new Date()
  now.value = d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0') + ' ' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0') + ':' + String(d.getSeconds()).padStart(2, '0')
}

async function load() {
  try {
    overview.value = await request.get('/admin/stats/overview')
    const res = await request.get('/admin/stats/trend', { params: { days: 30 } })
    trendData.value = Array.isArray(res) ? res : []
    await nextTick()
    initCharts()
  } catch (_) {}
}

function initCharts() {
  const dates = trendData.value.map((d: any) => (d.dateStr || d.datestr || '').toString().slice(5))
  const orderCounts = trendData.value.map((d: any) => Number(d.orderCount ?? d.ordercount ?? 0))
  const sales = trendData.value.map((d: any) => Number(d.sales ?? 0))

  const darkAxis = { axisLine: { lineStyle: { color: '#4a5568' } }, axisLabel: { color: '#a0aec0' }, splitLine: { lineStyle: { color: '#2d3748' } } }

  if (orderTrendRef.value) {
    if (!orderTrendChart) orderTrendChart = echarts.init(orderTrendRef.value)
    orderTrendChart.setOption({
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: dates, ...darkAxis },
      yAxis: { type: 'value', ...darkAxis },
      series: [{ name: '订单数', type: 'bar', data: orderCounts, itemStyle: { color: '#4299e1' } }]
    })
  }
  if (salesTrendRef.value) {
    if (!salesTrendChart) salesTrendChart = echarts.init(salesTrendRef.value)
    salesTrendChart.setOption({
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: dates, ...darkAxis },
      yAxis: { type: 'value', ...darkAxis },
      series: [{ name: '销售额', type: 'line', smooth: true, areaStyle: {}, data: sales, itemStyle: { color: '#48bb78' } }]
    })
  }
  if (orderBarRef.value) {
    if (!orderBarChart) orderBarChart = echarts.init(orderBarRef.value)
    orderBarChart.setOption({
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: dates, ...darkAxis },
      yAxis: { type: 'value', ...darkAxis },
      series: [{ name: '订单量', type: 'bar', data: orderCounts, itemStyle: { color: '#9f7aea' } }]
    })
  }
  if (pieRef.value && trendData.value.length) {
    if (!pieChart) pieChart = echarts.init(pieRef.value)
    const total = sales.reduce((a: number, b: number) => a + b, 0)
    const pieData = total > 0 ? dates.slice(-7).map((d, i) => ({ name: d, value: sales[sales.length - 7 + i] || 0 })) : [{ name: '暂无', value: 1 }]
    pieChart.setOption({
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item', backgroundColor: 'rgba(0,0,0,0.7)' },
      series: [{ type: 'pie', radius: ['40%', '70%'], data: pieData, label: { color: '#a0aec0' }, itemStyle: { borderColor: '#1a202c', borderWidth: 2 } }]
    })
  }
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  load()
})
onUnmounted(() => {
  if (timer) clearInterval(timer)
  orderTrendChart?.dispose()
  salesTrendChart?.dispose()
  orderBarChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.screen-wrap { position: fixed; inset: 0; z-index: 9999; min-height: 100vh; background: linear-gradient(180deg, #0f172a 0%, #1e293b 50%, #0f172a 100%); color: #e2e8f0; padding: 16px; box-sizing: border-box; overflow: auto; }
.screen-header { display: flex; align-items: center; justify-content: space-between; padding: 12px 24px; background: rgba(30,41,59,0.8); border-radius: 8px; margin-bottom: 16px; }
.screen-title { font-size: 20px; font-weight: 700; }
.screen-time { font-size: 14px; color: #94a3b8; }
.back-btn { color: #60a5fa; }
.screen-body { display: flex; gap: 16px; min-height: calc(100vh - 100px); }
.screen-left { width: 200px; flex-shrink: 0; background: rgba(30,41,59,0.6); border-radius: 8px; padding: 20px; }
.panel-title { font-size: 14px; color: #94a3b8; margin-bottom: 16px; }
.kpi-item { margin-bottom: 20px; }
.kpi-label { display: block; font-size: 12px; color: #94a3b8; margin-bottom: 4px; }
.kpi-value { font-size: 26px; font-weight: 700; }
.kpi-users .kpi-value { color: #48bb78; }
.kpi-products .kpi-value { color: #4299e1; }
.kpi-orders .kpi-value { color: #ed8936; }
.kpi-sales .kpi-value { color: #9f7aea; }
.screen-main { flex: 1; display: flex; flex-direction: column; gap: 16px; min-width: 0; }
.row { display: flex; gap: 16px; flex: 1; min-height: 200px; }
.row1 { flex: 1.2; }
.row2 { flex: 1; }
.chart-box { flex: 1; background: rgba(30,41,59,0.5); border-radius: 8px; padding: 12px; display: flex; flex-direction: column; min-width: 0; }
.chart-box.wide { flex: 2; }
.chart-title { font-size: 13px; color: #94a3b8; margin-bottom: 8px; }
.chart-inner { flex: 1; min-height: 160px; }
.cards-box { width: 180px; flex-shrink: 0; background: rgba(30,41,59,0.5); border-radius: 8px; padding: 12px; }
.card-title { font-size: 13px; color: #94a3b8; margin-bottom: 12px; }
.mini-cards { display: flex; flex-direction: column; gap: 10px; }
.mini-card { display: flex; flex-direction: column; padding: 10px; background: rgba(51,65,85,0.6); border-radius: 6px; }
.mini-val { font-size: 22px; font-weight: 700; color: #60a5fa; }
.mini-label { font-size: 12px; color: #94a3b8; margin-top: 4px; }
</style>
