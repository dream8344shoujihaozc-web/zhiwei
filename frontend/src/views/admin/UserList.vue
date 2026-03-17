<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索用户名/昵称" clearable style="width:200px" @keyup.enter="load" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width:100px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openEdit()">新增用户</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="role" label="角色" width="90">
          <template #default="{ row }">{{ roleLabel(row.role) }}</template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="140" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">{{ row.status === 1 ? '正常' : '禁用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)" :disabled="row.username === 'admin'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, sizes, prev, pager, next" @current-change="load" @size-change="load" style="margin-top:16px" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="480px" destroy-on-close @close="resetForm">
      <el-form :model="form" label-width="80">
        <el-form-item label="用户名" v-if="!form.id">
          <el-input v-model="form.username" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="密码" v-if="!form.id">
          <el-input v-model="form.password" type="password" placeholder="不填默认123456" show-password />
        </el-form-item>
        <el-form-item label="修改密码" v-if="form.id">
          <el-input v-model="form.password" type="password" placeholder="不填则不修改" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="昵称" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="状态" v-if="form.id">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" placeholder="角色">
            <el-option label="买家" value="buyer" />
            <el-option label="商家" value="merchant" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref<number | ''>('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const form = reactive<Record<string, any>>({ id: null, username: '', password: '', nickname: '', phone: '', email: '', status: 1, role: 'buyer' })

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/user/list', { params: { keyword: keyword.value, status: statusFilter.value || undefined, page: page.value, size: size.value } })
    list.value = res?.list ?? []
    total.value = res?.total ?? 0
  } finally {
    loading.value = false
  }
}

function roleLabel(code: string) {
  const map: Record<string, string> = { buyer: '买家', merchant: '商家', admin: '管理员' }
  return map[code] ?? code ?? '-'
}
function openEdit(row?: any) {
  if (row) {
    form.id = row.id
    form.username = row.username
    form.password = ''
    form.nickname = row.nickname ?? ''
    form.phone = row.phone ?? ''
    form.email = row.email ?? ''
    form.status = row.status ?? 1
    form.role = row.role ?? 'buyer'
  } else {
    form.id = null
    form.username = ''
    form.password = ''
    form.nickname = ''
    form.phone = ''
    form.email = ''
    form.status = 1
    form.role = 'buyer'
  }
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.phone = ''
  form.email = ''
  form.status = 1
  form.role = 'buyer'
}

async function submitForm() {
  if (!form.username && !form.id) {
    ElMessage.warning('请输入用户名')
    return
  }
  submitLoading.value = true
  try {
    await request.post('/admin/user/save', form)
    ElMessage.success(form.id ? '保存成功' : '新增成功')
    dialogVisible.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: any) {
  await ElMessageBox.confirm('确定删除该用户？', '提示', { type: 'warning' })
  try {
    await request.post('/admin/user/delete', { id: row.id })
    ElMessage.success('删除成功')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '删除失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
</style>
