<template>
  <div class="page-wrap" v-loading="loading">
    <el-button link @click="$router.back()">返回</el-button>
    <div v-if="product" class="detail">
      <div class="img-wrap">
        <el-image v-if="product.mainImage" :src="product.mainImage" fit="contain" class="main-img" />
        <div v-else class="no-img">暂无图片</div>
      </div>
      <div class="info">
        <h2>{{ product.name }}</h2>
        <p v-if="product.subtitle" class="subtitle">{{ product.subtitle }}</p>
        <p v-if="product.categoryName" class="category">分类：{{ product.categoryName }}</p>
        <p class="price">¥{{ product.price }}　库存 {{ product.stock }}</p>
        <div class="buy-row">
          <el-input-number v-model="quantity" :min="1" :max="product.stock || 1" :disabled="product.stock <= 0" />
          <el-button type="primary" @click="addCart" :disabled="product.stock <= 0" style="margin-left:12px">加入购物车</el-button>
        </div>
        <p v-if="product.stock <= 0" class="out-stock">当前无库存，暂不可购买</p>
      </div>
    </div>
    <el-card v-if="product && hasDetail" shadow="never" class="detail-card">
      <template #header><span>商品详情</span></template>
      <div v-if="isHtmlDetail" class="product-detail-html" v-html="sanitizedHtml" />
      <MdPreview v-else :id="previewId" :model-value="markdownBody" class="product-detail-md" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import DOMPurify from 'dompurify'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const id = computed(() => route.params.id)
const product = ref<any>(null)
const loading = ref(false)
const quantity = ref(1)
const previewId = 'product-detail-md'

const rawDetail = computed(() => {
  const d = product.value?.detail
  if (d == null || String(d).trim() === '') return ''
  return String(d)
})

const hasDetail = computed(() => rawDetail.value.trim() !== '')

const isHtmlDetail = computed(() => {
  const s = rawDetail.value
  if (/<!--\s*zhiwei:html\s*-->/i.test(s)) return true
  if (/<\s*html[\s>]/i.test(s) || /<!DOCTYPE/i.test(s)) return true
  const t = s.trim()
  if (t.startsWith('<') && /<[a-zA-Z][\w:-]*(\s|>|\/)/.test(t)) return true
  return false
})

const markdownBody = computed(() => {
  let s = rawDetail.value
  if (/<\s*html[\s>]/i.test(s) || /<!DOCTYPE/i.test(s)) {
    try {
      const doc = new DOMParser().parseFromString(s, 'text/html')
      s = doc.body?.innerText?.trim() || s.replace(/<[^>]+>/g, '\n').trim()
    } catch {
      s = s.replace(/<[^>]+>/g, '\n').trim()
    }
  }
  return s
})

const sanitizedHtml = computed(() => {
  let s = rawDetail.value.replace(/^\s*<!--\s*zhiwei:html\s*-->\s*\n?/i, '').trim()
  if (/<\s*html[\s>]/i.test(s) || /<!DOCTYPE/i.test(s)) {
    try {
      const doc = new DOMParser().parseFromString(s, 'text/html')
      s = doc.body?.innerHTML || s
    } catch { /* keep s */ }
  }
  return DOMPurify.sanitize(s, {
    ALLOWED_TAGS: [
      'p', 'br', 'div', 'span', 'strong', 'b', 'em', 'i', 'u', 's', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
      'ul', 'ol', 'li', 'a', 'img', 'blockquote', 'pre', 'code', 'table', 'thead', 'tbody', 'tr', 'th', 'td',
      'hr', 'sub', 'sup'
    ],
    ALLOWED_ATTR: ['href', 'src', 'alt', 'title', 'class', 'target', 'rel', 'colspan', 'rowspan']
  })
})

async function load() {
  if (!id.value) return
  loading.value = true
  try {
    product.value = await request.get('/product/detail/' + id.value)
  } catch (e: any) {
    ElMessage.error(e?.message || '商品加载失败')
  } finally {
    loading.value = false
  }
}
async function addCart() {
  if (!userStore.token) {
    ElMessage.info('请先登录后再加入购物车')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    await request.post('/cart/add', { productId: id.value, quantity: quantity.value })
    ElMessage.success('已加入购物车')
  } catch (e: any) {
    ElMessage.error(e?.message || '失败')
  }
}
onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; max-width: 960px; margin: 0 auto; box-sizing: border-box; }
.detail { display: flex; gap: 24px; margin-top: 16px; }
.img-wrap { width: 320px; height: 240px; flex-shrink: 0; background: #f5f7fa; border-radius: 8px; overflow: hidden; }
.main-img { width: 100%; height: 100%; }
.no-img { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #909399; }
.info { flex: 1; min-width: 0; }
.info h2 { margin: 0 0 12px; font-size: 20px; }
.subtitle { margin: 0 0 8px; color: #909399; font-size: 14px; }
.category { margin: 0 0 8px; color: #606266; font-size: 14px; }
.price { margin: 0 0 16px; font-size: 18px; color: #f56c6c; font-weight: 600; }
.buy-row { display: flex; align-items: center; gap: 12px; }
.out-stock { margin-top: 8px; color: #f56c6c; font-size: 13px; }
.detail-card { margin-top: 24px; }
.product-detail-html { line-height: 1.75; word-break: break-word; color: #303133; }
.product-detail-html :deep(img) { max-width: 100%; height: auto; }
.product-detail-html :deep(a) { color: var(--el-color-primary); }
.product-detail-md { text-align: left; }
</style>
