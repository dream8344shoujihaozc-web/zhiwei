<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <h3 class="page-title">订单处理</h3>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING_PAY'" type="info">待支付</el-tag>
            <el-tag v-else-if="row.status === 'PAID' || row.status === 'PENDING_SHIP'" type="warning">待发货</el-tag>
            <el-tag v-else-if="row.status === 'SHIPPED'" type="primary">已发货</el-tag>
            <el-tag v-else-if="row.status === 'COMPLETED'" type="success">已完成</el-tag>
            <el-tag v-else>{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PAID' || row.status === 'PENDING_SHIP'" link type="primary" @click="ship(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无订单" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const list = ref<any[]>([])
const loading = ref(false)
const router = useRouter()

async function load() {
  loading.value = true
  try {
    const res = await request.get('/merchant/order/list')
    list.value = res?.list ?? res ?? []
  } finally {
    loading.value = false
  }
}

function goDetail(row: any) {
  router.push(`/merchant/order/${row.id}`)
}

async function ship(row: any) {
  try {
    await request.post('/merchant/order/ship', { orderId: row.id, company: '顺丰', trackingNo: 'SF' + Date.now() })
    ElMessage.success('已发货')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; box-sizing: border-box; }
.page-title { margin: 0 0 16px; font-size: 18px; }
</style>
