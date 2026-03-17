<template>
  <el-container class="buyer-layout">
    <el-header class="header">
      <div class="logo" @click="$router.push('/buyer')">
        <span class="logo-text">智维</span>
        <span class="logo-desc">电脑商城</span>
      </div>
      <el-menu mode="horizontal" :default-active="active" router class="nav-menu">
        <el-menu-item index="/buyer">首页</el-menu-item>
        <el-menu-item index="/buyer/cart">购物车</el-menu-item>
        <el-menu-item index="/buyer/order">我的订单</el-menu-item>
        <el-menu-item index="/buyer/diy">DIY装机</el-menu-item>
        <el-menu-item index="/buyer/article">资讯社区</el-menu-item>
        <el-menu-item index="/buyer/tianti">天梯图</el-menu-item>
        <el-menu-item index="/buyer/chat">智能客服</el-menu-item>
        <el-menu-item index="/buyer/download">系统下载</el-menu-item>
      </el-menu>
      <div v-if="!userStore.token" class="guest-actions">
        <el-button type="primary" link @click="$router.push({ path: '/login', query: { redirect: $route.fullPath } })">登录</el-button>
        <el-button type="primary" link @click="$router.push('/register')">注册</el-button>
      </div>
      <el-dropdown v-else trigger="click" @command="handleCommand">
        <span class="user-area">
          {{ userStore.nickname || userStore.username || '用户' }} <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main class="main"><router-view /></el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ArrowDown } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const active = computed(() => route.path)

function handleCommand(cmd: string) {
  if (cmd === 'profile') router.push('/buyer/profile')
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.buyer-layout { min-height: 100vh; background: #f5f7fa; }
.header {
  display: flex; align-items: center; padding: 0 24px;
  background: #1a365d;
  box-shadow: 0 1px 4px rgba(0,0,0,.15);
}
.logo { display: flex; flex-direction: column; margin-right: 32px; cursor: pointer; }
.logo-text { font-size: 22px; font-weight: 700; color: #fff; }
.logo-desc { font-size: 12px; color: rgba(255,255,255,.85); }
.nav-menu { flex: 1; border: none; background: transparent !important; }
.nav-menu :deep(.el-menu-item) { color: #e2e8f0; background: transparent !important; border: none; }
.nav-menu :deep(.el-menu-item:hover) { color: #fff; background: rgba(255,255,255,.1) !important; }
.nav-menu :deep(.el-menu-item.is-active) { color: #93c5fd; background: rgba(255,255,255,.08) !important; }
.user-area { display: flex; align-items: center; gap: 4px; cursor: pointer; color: #e2e8f0; }
.guest-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
.guest-actions :deep(.el-button) { color: #e2e8f0 !important; }
.guest-actions :deep(.el-button:hover) { color: #fff !important; }
.main { padding: 20px; background: #f5f7fa; }
</style>
