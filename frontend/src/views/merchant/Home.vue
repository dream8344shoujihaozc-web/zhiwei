<template>
  <div class="merchant-home">
    <div class="welcome-card">
      <el-card shadow="hover">
        <div class="welcome-row">
          <div>
            <h2>商家工作台</h2>
            <p>欢迎回来，{{ userStore.nickname }}。请使用上方菜单管理商品与订单。</p>
          </div>
        </div>
      </el-card>
    </div>
    <div class="banner-row">
      <el-card shadow="hover" class="banner-card">
        <el-carousel height="160px" :interval="4500" arrow="hover">
          <el-carousel-item v-for="(item, i) in tips" :key="i">
            <div class="tip-item" :style="{ background: item.bg }">
              <span class="tip-text">{{ item.text }}</span>
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-card>
    </div>
    <div class="quick-links">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-card shadow="hover" class="quick-card" @click="$router.push('/merchant/product')">
            <div class="quick-icon">商品</div>
            <div class="quick-label">商品管理</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="quick-card" @click="$router.push('/merchant/order')">
            <div class="quick-icon">订单</div>
            <div class="quick-label">订单处理</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="quick-card" @click="$router.push('/merchant/stats')">
            <div class="quick-icon">统计</div>
            <div class="quick-label">数据统计</div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const tips = ref([
  { text: '及时处理待发货订单，提升买家体验', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { text: '数据统计可查看本店销售额与趋势', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { text: '新商品需管理员审核通过后上架', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])
</script>

<style scoped>
.merchant-home { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.welcome-card { margin-bottom: 20px; }
.welcome-row { padding: 8px 0; }
.welcome-row h2 { margin: 0 0 8px; font-size: 20px; }
.welcome-row p { margin: 0; color: #606266; }
.banner-row { margin-bottom: 20px; }
.banner-card { border-radius: 8px; overflow: hidden; }
.tip-item { height: 100%; display: flex; align-items: center; justify-content: center; color: #fff; }
.tip-text { font-size: 16px; }
.quick-links { margin-top: 24px; }
.quick-card { text-align: center; cursor: pointer; border-radius: 8px; }
.quick-icon { font-size: 28px; font-weight: 700; color: #409EFF; }
.quick-label { font-size: 14px; color: #606266; margin-top: 8px; }
</style>
