<template>
  <el-container class="admin-layout">
    <el-aside width="200px" class="admin-aside">
      <div class="logo">智维管理后台</div>
      <el-menu :default-active="active" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/admin"><el-icon><House /></el-icon><span>首页</span></el-menu-item>
        <el-menu-item index="/admin/order"><el-icon><Goods /></el-icon><span>订单管理</span></el-menu-item>
        <el-menu-item index="/admin/user"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/product"><el-icon><Goods /></el-icon><span>商品审核</span></el-menu-item>
        <el-menu-item index="/admin/category"><el-icon><Menu /></el-icon><span>分类管理</span></el-menu-item>
        <el-menu-item index="/admin/brand"><el-icon><Collection /></el-icon><span>品牌管理</span></el-menu-item>
        <el-menu-item index="/admin/article"><el-icon><Document /></el-icon><span>资讯管理</span></el-menu-item>
        <el-menu-item index="/admin/stats"><el-icon><DataAnalysis /></el-icon><span>数据统计</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="admin-main-wrap">
      <el-header class="admin-header">
        <span class="header-title">{{ pageTitle }}</span>
        <div class="header-right">
          <span class="nickname">{{ userStore.nickname }}</span>
          <el-button type="primary" link @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { House, User, Goods, Menu, Collection, DataAnalysis, Document } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const active = computed(() => route.path)

const pageTitle = computed(() => {
  const map: Record<string, string> = {
    '/admin': '首页',
    '/admin/order': '订单管理',
    '/admin/user': '用户管理',
    '/admin/product': '商品审核',
    '/admin/category': '分类管理',
    '/admin/brand': '品牌管理',
    '/admin/article': '资讯管理',
    '/admin/stats': '数据统计'
  }
  return map[route.path] || '管理后台'
})

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout { height: 100vh; }
.admin-aside { background: #304156; }
.logo { height: 50px; line-height: 50px; text-align: center; color: #fff; font-weight: bold; font-size: 16px; }
.admin-main-wrap { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.admin-header { display: flex; align-items: center; justify-content: space-between; padding: 0 20px; background: #fff; border-bottom: 1px solid #e6e6e6; }
.header-title { font-size: 18px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 12px; }
.nickname { color: #606266; font-size: 14px; }
.admin-content { flex: 1; padding: 20px; background: #f0f2f5; overflow: auto; display: flex; flex-direction: column; align-items: center; }
.admin-content > * { max-width: 1200px; width: 100%; margin: 0; box-sizing: border-box; }
</style>
