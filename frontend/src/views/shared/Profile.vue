<template>
  <div class="profile-page">
    <el-card shadow="never" class="form-card">
      <template #header><span>个人资料</span></template>
      <el-form :model="form" label-width="100">
        <el-form-item label="用户名"><el-input v-model="form.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" placeholder="昵称" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" placeholder="手机号" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="邮箱" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveProfile" :loading="saving">保存</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never" class="form-card">
      <template #header><span>修改密码</span></template>
      <el-form :model="pwdForm" label-width="100">
        <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="原密码" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少6位" /></el-form-item>
        <el-form-item><el-button type="primary" @click="savePassword" :loading="pwdSaving">修改密码</el-button></el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, updatePassword } from '@/api/user'

const form = reactive<Record<string, string>>({ username: '', nickname: '', phone: '', email: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })
const saving = ref(false)
const pwdSaving = ref(false)

async function load() {
  const data = await getProfile()
  form.username = data?.username ?? ''
  form.nickname = data?.nickname ?? ''
  form.phone = data?.phone ?? ''
  form.email = data?.email ?? ''
}

async function saveProfile() {
  saving.value = true
  try {
    await updateProfile({ nickname: form.nickname, phone: form.phone, email: form.email })
    ElMessage.success('保存成功')
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }
  pwdSaving.value = true
  try {
    await updatePassword(pwdForm.oldPassword, pwdForm.newPassword)
    ElMessage.success('密码已修改')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } catch (e: any) {
    ElMessage.error(e?.message || '修改失败')
  } finally {
    pwdSaving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.profile-page { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.form-card { margin-bottom: 20px; }
</style>
