<template>
  <div class="stats-page">
    <div class="toolbar">
      <el-button type="primary" @click="$router.push('/screen')">数据大屏（全屏）</el-button>
    </div>
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-users">
          <div class="stat-icon"><el-icon :size="28"><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalUsers ?? 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-products">
          <div class="stat-icon"><el-icon :size="28"><Goods /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalProducts ?? 0 }}</div>
            <div class="stat-label">商品总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-orders">
          <div class="stat-icon"><el-icon :size="28"><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalOrders ?? 0 }}</div>
            <div class="stat-label">订单总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-sales">
          <div class="stat-icon"><el-icon :size="28"><Money /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">¥{{ overview.totalSales ?? 0 }}</div>
            <div class="stat-label">销售总额</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>近 7 日趋势</span>
            <el-radio-group v-model="trendDays" size="small" style="float:right" @change="loadTrend">
              <el-radio-button :label="7">7天</el-radio-button>
              <el-radio-button :label="30">30天</el-radio-button>
            </el-radio-group>
          </template>
          <div ref="trendChartRef" class="trend-chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>销售额趋势</span></template>
          <div ref="salesChartRef" class="trend-chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="desc-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header><span>数据说明</span></template>
          <ul class="desc-list">
            <li>用户总数：平台注册用户数（含买家、商家、管理员）。</li>
            <li>商品总数：已通过审核且上架的商品数量。</li>
            <li>订单总数：全部订单数量（含待支付、已支付、已发货等）。</li>
            <li>销售总额：已支付订单的实付金额汇总。</li>
            <li>趋势图：按日统计订单数量与销售额，便于观察近期运营变化。</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import { User, Goods, Document, Money } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const overview = ref<Record<string, any>>({})
const loading = ref(false)
const trendDays = ref(7)
const trendData = ref<any[]>([])
const trendChartRef = ref<HTMLElement | null>(null)
const salesChartRef = ref<HTMLElement | null>(null)
let trendChart: any = null
let salesChart: any = null

async function loadOverview() {
  loading.value = true
  try {
    overview.value = await request.get('/admin/stats/overview')
  } finally {
    loading.value = false
  }
}

async function loadTrend() {
  try {
    const res = await request.get('/admin/stats/trend', { params: { days: trendDays.value } })
    trendData.value = Array.isArray(res) ? res : []
  } catch (_) {
    trendData.value = []
  }
  await nextTick()
  updateTrendChart()
  updateSalesChart()
}

function updateTrendChart() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const dates = trendData.value.map((d: any) => (d.dateStr || d.datestr || '').toString().slice(5))
  const orderCounts = trendData.value.length ? trendData.value.map((d: any) => Number(d.orderCount ?? d.ordercount ?? 0)) : [0]
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数'] },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ name: '订单数', type: 'line', smooth: true, data: orderCounts, itemStyle: { color: '#409EFF' } }]
  })
}

function updateSalesChart() {
  if (!salesChartRef.value) return
  if (!salesChart) salesChart = echarts.init(salesChartRef.value)
  const dates = trendData.value.map((d: any) => (d.dateStr || d.datestr || '').toString().slice(5))
  const sales = trendData.value.length ? trendData.value.map((d: any) => Number(d.sales ?? 0)) : [0]
  salesChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['销售额(元)'] },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value' },
    series: [{ name: '销售额(元)', type: 'line', smooth: true, data: sales, itemStyle: { color: '#67C23A' } }]
  })
}

onMounted(() => {
  loadOverview()
  loadTrend()
})
</script>

<style scoped>
.stats-page { width: 100%; }
.toolbar { margin-bottom: 16px; }
.stats-row { margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 52px; height: 52px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #fff; }
.stat-users .stat-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-products .stat-icon { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-orders .stat-icon { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.stat-sales .stat-icon { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
.stat-value { font-size: 22px; font-weight: 700; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.chart-row { margin-top: 20px; }
.chart-card { width: 100%; }
.trend-chart { width: 100%; height: 280px; }
.desc-row { margin-top: 20px; }
.desc-list { margin: 0; padding-left: 20px; color: #606266; line-height: 1.8; }
</style>
