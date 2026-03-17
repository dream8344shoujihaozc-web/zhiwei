<template>
  <div class="buyer-home">
    <div class="banner-section">
      <el-card shadow="never" class="banner-card">
        <el-carousel height="200px" :interval="4000" arrow="hover">
          <el-carousel-item v-for="(item, i) in banners" :key="i">
            <div class="banner-item" :style="{ background: item.bg }">
              <span class="banner-title">{{ item.title }}</span>
              <span class="banner-sub">{{ item.sub }}</span>
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-card>
    </div>
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索电脑、配件" clearable class="search-input" @keyup.enter="load" />
      <el-button type="primary" @click="load">搜索</el-button>
    </div>
    <h3 class="section-title">热门商品</h3>
    <el-row :gutter="20" v-loading="loading" class="product-grid">
      <el-col :xs="12" :sm="8" :md="6" v-for="p in list" :key="p.id">
        <el-card shadow="hover" class="product-card" @click="$router.push('/buyer/product/'+p.id)">
          <div class="product-img-wrap">
            <img v-if="p.mainImage" :src="p.mainImage" class="product-img" />
            <span v-else class="product-placeholder">暂无图</span>
          </div>
          <div class="product-name">{{ p.name }}</div>
          <div class="product-price">¥{{ p.price }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && list.length === 0" description="暂无商品" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const list = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const banners = ref([
  { title: '智维电脑商城', sub: '正品电脑 放心选购', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: 'DIY 装机', sub: '自选配件 兼容校验', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '品质保障', sub: '售后无忧', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

async function load() {
  loading.value = true
  try {
    const res = await request.get('/product/list', { params: { keyword: keyword.value, page: 1, size: 24 } })
    list.value = res?.list ?? res ?? []
  } catch (_) {
    list.value = []
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.buyer-home { max-width: 1200px; margin: 0 auto; }
.banner-section { margin-bottom: 24px; }
.banner-card { border-radius: 12px; overflow: hidden; }
.banner-item { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; }
.banner-title { font-size: 24px; font-weight: 600; }
.banner-sub { font-size: 14px; margin-top: 8px; opacity: .95; }
.search-bar { display: flex; gap: 12px; margin-bottom: 20px; }
.search-input { max-width: 320px; }
.section-title { font-size: 18px; margin-bottom: 16px; color: #303133; }
.product-grid { min-height: 200px; }
.product-card { border-radius: 8px; cursor: pointer; }
.product-img-wrap { height: 140px; background: #f5f7fa; border-radius: 6px; overflow: hidden; }
.product-img { width: 100%; height: 100%; object-fit: cover; }
.product-placeholder { display: flex; height: 100%; align-items: center; justify-content: center; color: #909399; font-size: 14px; }
.product-name { margin-top: 12px; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-price { color: #f56c6c; font-weight: 700; font-size: 16px; margin-top: 8px; }
</style>
