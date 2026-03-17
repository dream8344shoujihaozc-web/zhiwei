<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="openEdit()">新增分类</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="400px" destroy-on-close @close="resetForm">
      <el-form :model="form" label-width="80">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
const dialogVisible = ref(false)
const submitLoading = ref(false)
const form = reactive<Record<string, any>>({ id: null, name: '', sort: 0 })

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/category/list')
    list.value = Array.isArray(res) ? res : (res?.list ?? [])
  } finally {
    loading.value = false
  }
}

function openEdit(row?: any) {
  if (row) {
    form.id = row.id
    form.name = row.name ?? ''
    form.sort = row.sort ?? 0
  } else {
    form.id = null
    form.name = ''
    form.sort = 0
  }
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.name = ''
  form.sort = 0
}

async function submitForm() {
  if (!form.name) {
    ElMessage.warning('请输入名称')
    return
  }
  submitLoading.value = true
  try {
    await request.post('/admin/category/save', form)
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
  await ElMessageBox.confirm('确定删除该分类？', '提示', { type: 'warning' })
  try {
    await request.post('/admin/category/delete', { id: row.id })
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
.toolbar { margin-bottom: 16px; }
</style>
