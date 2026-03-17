<template>
  <div class="diy-page page-wrap">
    <el-card shadow="never" class="intro-card">
      <h2>DIY 装机</h2>
      <p>按类型选择配件，仅展示有库存的配件，系统将计算总价；选好后可加入购物车或直接下单。</p>
    </el-card>
    <div class="diy-body">
      <el-row :gutter="24">
        <el-col :span="16">
          <el-card shadow="never" class="type-card">
            <template #header><span>选择配件</span></template>
            <div class="type-grid">
              <div v-for="t in templates" :key="t.id" class="type-row">
                <label class="type-label">{{ t.name }}</label>
                <el-select v-model="selected[t.id]" placeholder="请选择" clearable filterable class="type-select" @change="onSelectChange">
                  <el-option v-for="p in productsByType[t.id] || []" :key="p.id" :label="`${p.name} ¥${p.price}`" :value="p.id" />
                </el-select>
                <p v-if="(productsByType[t.id] || []).length === 0" class="no-data">暂无配件</p>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="summary-card">
            <template #header><span>配置清单</span></template>
            <div v-for="item in summaryItems" :key="item.productId" class="summary-row">
              <span class="name">{{ item.name }}</span>
              <span class="price">¥{{ item.price }}</span>
            </div>
            <el-divider v-if="summaryItems.length" />
            <div class="total-row">
              <span>合计</span>
              <span class="total-price">¥{{ summaryTotal }}</span>
            </div>
            <el-button type="primary" class="btn-add" :disabled="!summaryItems.length" @click="addToCart">加入购物车</el-button>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const templates = ref<any[]>([])
const productsByType = ref<Record<number, any[]>>({})
const selected = reactive<Record<number, number>>({})
const summaryItems = ref<any[]>([])
const summaryTotal = ref(0)

async function loadTemplates() {
  const res = await request.get('/diy/templates')
  templates.value = Array.isArray(res) ? res : []
  for (const t of templates.value) {
    selected[t.id] = null as any
    const list = await request.get('/diy/products', { params: { templateId: t.id } })
    productsByType.value[t.id] = Array.isArray(list) ? list : []
  }
}

function onSelectChange() {
  refreshSummary()
}

/** 仅用有库存的选中配件在本地汇总名称与价格，保证合计正确且加入购物车不会因无库存报错 */
function refreshSummary() {
  const ids = Object.values(selected).filter(Boolean) as number[]
  if (ids.length === 0) {
    summaryItems.value = []
    summaryTotal.value = 0
    return
  }
  const items: { productId: number; name: string; price: number }[] = []
  let total = 0
  for (const list of Object.values(productsByType.value)) {
    if (!Array.isArray(list)) continue
    for (const p of list) {
      if (!p || !ids.includes(p.id)) continue
      const stock = p.stock != null ? Number(p.stock) : 0
      if (stock <= 0) continue
      const price = Number(p.price)
      items.push({ productId: p.id, name: p.name || '', price })
      total += price
    }
  }
  summaryItems.value = items
  summaryTotal.value = total
}

async function addToCart() {
  if (!userStore.token) {
    ElMessage.info('请先登录后再加入购物车')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const ids = summaryItems.value.map((i: any) => i.productId)
  if (ids.length === 0) {
    ElMessage.warning('请至少选择一件有库存的配件')
    return
  }
  try {
    for (const id of ids) {
      await request.post('/cart/add', { productId: id, quantity: 1 })
    }
    ElMessage.success('已加入购物车')
  } catch (e: any) {
    ElMessage.error(e?.message || '加入失败')
  }
}

onMounted(loadTemplates)
watch(selected, () => refreshSummary(), { deep: true })
</script>

<style scoped>
.diy-page { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.intro-card { margin-bottom: 16px; }
.intro-card h2 { margin: 0 0 6px; font-size: 18px; }
.intro-card p { margin: 0; font-size: 13px; color: #606266; }
.type-card { margin-bottom: 0; }
.type-card :deep(.el-card__header) { padding: 10px 16px; }
.type-card :deep(.el-card__body) { padding: 12px 16px; }
.type-grid { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 8px 12px; }
.type-row { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.type-label { font-size: 12px; color: #606266; margin: 0; }
.type-select { width: 100%; }
.no-data { margin: 0; font-size: 12px; color: #909399; }
.summary-card { position: sticky; top: 20px; }
.summary-row { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 14px; }
.summary-row .name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 160px; }
.summary-row .price { color: #f56c6c; }
.total-row { display: flex; justify-content: space-between; font-size: 16px; font-weight: 700; }
.total-price { color: #f56c6c; font-size: 20px; }
.btn-add { width: 100%; margin-top: 16px; }
</style>
