<template>
  <div class="admin-home">
    <div class="logo-area">
      <div class="logo-box">
        <span class="logo-text">智维</span>
        <span class="logo-desc">电脑商城管理后台</span>
      </div>
    </div>
    <div class="carousel-area">
      <el-card shadow="hover" class="carousel-card">
        <el-carousel height="280px" :interval="4000" arrow="hover">
          <el-carousel-item v-for="(item, i) in banners" :key="i">
            <div class="banner-item" :style="{ background: item.bg }">
              <span class="banner-title">{{ item.title }}</span>
              <span class="banner-sub">{{ item.sub }}</span>
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const banners = ref([
  { title: '智维电脑商城', sub: '高效整合电脑销售与平台管理', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '多角色协同', sub: '买家 · 商家 · 管理员', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '数据与运营', sub: '商品审核 · 订单处理 · 数据统计', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])
</script>

<style scoped>
.admin-home { width: 100%; }
.logo-area { text-align: center; padding: 24px 0; }
.logo-box { display: inline-flex; flex-direction: column; align-items: center; gap: 8px; }
.logo-text { font-size: 36px; font-weight: 700; color: #303133; letter-spacing: 4px; }
.logo-desc { font-size: 14px; color: #909399; }
.carousel-area { margin-top: 16px; }
.carousel-card { border-radius: 8px; overflow: hidden; }
.banner-item { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; }
.banner-title { font-size: 28px; font-weight: 600; margin-bottom: 8px; }
.banner-sub { font-size: 14px; opacity: 0.95; }
</style>
