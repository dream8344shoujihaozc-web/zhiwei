<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索" clearable style="width:200px" @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
        <el-button type="primary" @click="openEdit()">新增资讯</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">{{ row.createdAt ? row.createdAt.substring(0, 16) : '' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无资讯" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑资讯' : '新增资讯'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="80">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="资讯标题" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="2" placeholder="摘要（可选）" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="8" placeholder="正文内容，支持HTML" /></el-form-item>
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
import { ElMessage } from 'element-plus'

const keyword = ref('')
const list = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const form = reactive<Record<string, any>>({ id: null, title: '', summary: '', content: '' })

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/article/list', { params: { keyword: keyword.value || undefined, page: 1, size: 100 } })
    list.value = res?.list ?? []
  } finally {
    loading.value = false
  }
}

function openEdit(row?: any) {
  if (row) {
    form.id = row.id
    form.title = row.title
    form.summary = row.summary ?? ''
    form.content = row.content ?? ''
  } else {
    form.id = null
    form.title = ''
    form.summary = ''
    form.content = ''
  }
  dialogVisible.value = true
}

async function submitForm() {
  if (!form.title) {
    ElMessage.warning('请输入标题')
    return
  }
  submitLoading.value = true
  try {
    await request.post('/admin/article/save', form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
</style>
