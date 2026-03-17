<template>
  <div class="merchant-stats">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">商品数</div>
          <div class="stat-value">{{ overview.totalProducts ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">订单总数</div>
          <div class="stat-value">{{ overview.totalOrders ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">销售总额</div>
          <div class="stat-value">¥{{ overview.totalSales ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card shadow="never" class="chart-card">
      <template #header>
        <span>近7日趋势</span>
        <el-radio-group v-model="days" size="small" style="float:right" @change="loadTrend">
          <el-radio-button :label="7">7天</el-radio-button>
          <el-radio-button :label="30">30天</el-radio-button>
        </el-radio-group>
      </template>
      <div ref="chartRef" class="chart-inner"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const overview = ref<Record<string, any>>({})
const trendData = ref<any[]>([])
const days = ref(7)
const chartRef = ref<HTMLElement | null>(null)
let chart: any = null

async function loadOverview() {
  try {
    overview.value = await request.get('/merchant/stats/overview')
  } catch (_) {}
}

async function loadTrend() {
  try {
    const res = await request.get('/merchant/stats/trend', { params: { days: days.value } })
    trendData.value = Array.isArray(res) ? res : []
  } catch (_) {
    trendData.value = []
  }
  await nextTick()
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  const dates = trendData.value.map((d: any) => (d.dateStr || d.datestr || '').toString().slice(5))
  const sales = trendData.value.map((d: any) => Number(d.sales ?? 0))
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value' },
    series: [{ name: '销售额', type: 'line', smooth: true, data: sales, itemStyle: { color: '#409EFF' } }]
  })
}

onMounted(() => {
  loadOverview()
  loadTrend()
})
</script>

<style scoped>
.merchant-stats { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.stats-row { margin-bottom: 20px; }
.stat-card { text-align: center; }
.stat-label { font-size: 14px; color: #909399; }
.stat-value { font-size: 24px; font-weight: 700; color: #303133; margin-top: 8px; }
.chart-card { margin-top: 20px; }
.chart-inner { height: 280px; }
</style>
