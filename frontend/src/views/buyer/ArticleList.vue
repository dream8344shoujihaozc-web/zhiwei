<template>
  <div class="page-wrap">
    <el-card shadow="never" class="article-card">
      <h2 class="page-title">资讯社区</h2>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索资讯" clearable style="width:240px" @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
      <div class="article-list">
        <div v-for="a in list" :key="a.id" class="article-item" @click="$router.push('/buyer/article/' + a.id)">
          <h3 class="item-title">{{ a.title }}</h3>
          <p v-if="a.summary" class="summary">{{ a.summary }}</p>
          <span class="meta">{{ a.createdAt ? a.createdAt.substring(0, 10) : '' }}</span>
        </div>
      </div>
      <el-empty v-if="!loading && list.length === 0" description="暂无资讯" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const keyword = ref('')
const list = ref<any[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await request.get('/article/list', { params: { keyword: keyword.value || undefined, page: 1, size: 50 } })
    list.value = res?.list ?? []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; max-width: 800px; margin: 0 auto; }
.article-card { background: #ffffff; }
.article-card :deep(.el-card__body) { background: #fff; color: #303133; }
.page-title { margin: 0 0 16px; font-size: 20px; font-weight: 600; color: #303133; }
.search-bar { display: flex; gap: 12px; margin: 16px 0; }
.article-list { margin-top: 20px; }
.article-item { padding: 16px 0; border-bottom: 1px solid #ebeef5; cursor: pointer; color: #303133; }
.article-item:hover { background: #f5f7fa; }
.item-title { margin: 0 0 8px; font-size: 16px; font-weight: 600; color: #303133; }
.summary { margin: 0 0 8px; color: #606266; font-size: 14px; }
.meta { font-size: 12px; color: #606266; }
</style>
