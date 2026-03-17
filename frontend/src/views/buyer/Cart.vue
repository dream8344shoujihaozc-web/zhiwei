<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <h3 class="page-title">购物车</h3>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <span :class="{ 'no-stock': !hasStock(row) }">{{ row.productName }}</span>
            <span v-if="!hasStock(row)" class="stock-tag">无货</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.quantity"
              :min="1"
              :max="maxQty(row)"
              :disabled="!hasStock(row)"
              size="small"
              @change="(val: number) => updateQty(row, val)"
            />
            <span class="stock-hint">库存 {{ row.stock ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="小计" width="100">
          <template #default="{ row }">¥{{ (Number(row.price) * (row.quantity || 0)).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="toolbar">
        <el-button type="primary" @click="goCheckout" :disabled="!validList.length">去结算</el-button>
        <span v-if="list.length && !validList.length" class="tip">当前无有效商品可结算，请移除无货商品</span>
      </div>
      <el-empty v-if="!loading && !list.length" description="购物车为空" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const list = ref<any[]>([])
const loading = ref(false)

function hasStock(row: any) {
  const s = row.stock != null ? Number(row.stock) : 0
  return s > 0
}
function maxQty(row: any) {
  const s = row.stock != null ? Number(row.stock) : 0
  return Math.max(1, s)
}

const validList = computed(() => list.value.filter((row: any) => hasStock(row) && (row.quantity || 0) <= maxQty(row)))

async function load() {
  loading.value = true
  try {
    const res = await request.get('/cart/list')
    list.value = res?.list ?? res ?? []
  } finally {
    loading.value = false
  }
}

async function updateQty(row: any, val: number) {
  if (val == null || val < 1) return
  const max = maxQty(row)
  const qty = Math.min(val, max)
  if (qty !== row.quantity) row.quantity = qty
  try {
    await request.post('/cart/updateQuantity', { id: row.id, quantity: qty })
    ElMessage.success('已更新数量')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
    load()
  }
}

async function remove(id: number) {
  try {
    await request.post('/cart/remove', { id })
    load()
  } catch (_) {}
}
function goCheckout() {
  router.push('/buyer/checkout')
}
onMounted(load)
</script>
<style scoped>
.page-wrap { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.page-title { margin: 0 0 16px; font-size: 18px; }
.no-stock { color: #909399; }
.stock-tag { margin-left: 8px; font-size: 12px; color: #f56c6c; }
.stock-hint { margin-left: 8px; font-size: 12px; color: #909399; }
.toolbar { margin-top: 16px; display: flex; align-items: center; gap: 12px; }
.tip { font-size: 13px; color: #e6a23c; }
</style>
