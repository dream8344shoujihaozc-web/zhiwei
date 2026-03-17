<template>
  <el-container class="merchant-layout">
    <el-header class="header">
      <div class="logo" @click="$router.push('/merchant')">
        <span class="logo-text">智维</span>
        <span class="logo-desc">商家中心</span>
      </div>
      <el-menu mode="horizontal" :default-active="active" router class="nav-menu">
        <el-menu-item index="/merchant">首页</el-menu-item>
        <el-menu-item index="/merchant/product">商品管理</el-menu-item>
        <el-menu-item index="/merchant/order">订单处理</el-menu-item>
        <el-menu-item index="/merchant/stats">数据统计</el-menu-item>
      </el-menu>
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-area">
          {{ userStore.nickname }} <el-icon><ArrowDown /></el-icon>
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
  if (cmd === 'profile') router.push('/merchant/profile')
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.merchant-layout { min-height: 100vh; background: #f5f7fa; }
.header { display: flex; align-items: center; padding: 0 24px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,.08); }
.logo { display: flex; flex-direction: column; margin-right: 32px; cursor: pointer; }
.logo-text { font-size: 22px; font-weight: 700; color: #303133; }
.logo-desc { font-size: 12px; color: #909399; }
.nav-menu { flex: 1; border: none; }
.user-area { display: flex; align-items: center; gap: 4px; cursor: pointer; color: #606266; }
.main { padding: 20px; }
</style>
