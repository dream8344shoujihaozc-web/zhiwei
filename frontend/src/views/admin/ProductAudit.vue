<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="tip">
        管理员可直接编辑商家商品，并在任何时候通过/拒绝审核；拒绝后商品将自动下架。
      </div>
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width:200px" @keyup.enter="load" />
        <el-select v-model="auditFilter" placeholder="审核状态" clearable style="width:140px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="merchantName" label="商家" width="120" show-overflow-tooltip />
        <el-table-column prop="brandName" label="品牌" width="120" show-overflow-tooltip />
        <el-table-column prop="name" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" @click="audit(row.id, 1)">通过</el-button>
            <el-button link type="danger" @click="audit(row.id, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无商品" />
    </el-card>

    <el-dialog v-model="dialogVisible" title="编辑商品" width="520px" destroy-on-close @close="resetForm">
      <el-form :model="form" label-width="90">
        <el-form-item label="名称"><el-input v-model="form.name" placeholder="商品名称" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品图片">
          <div class="img-row">
            <el-upload :show-file-list="false" :http-request="uploadMainImage" accept="image/*">
              <el-button type="primary" plain>本地上传</el-button>
            </el-upload>
            <el-input v-model="form.mainImage" placeholder="或粘贴图片URL（选填）" clearable style="flex:1" />
          </div>
          <div v-if="form.mainImage" class="img-preview"><el-image :src="form.mainImage" style="max-width:160px;max-height:100px" fit="contain" /></div>
        </el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const list = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const auditFilter = ref<number | undefined>()
const dialogVisible = ref(false)
const submitLoading = ref(false)
const categories = ref<any[]>([])
const brands = ref<any[]>([])
const form = reactive<Record<string, any>>({ id: null, name: '', categoryId: null, brandId: null, mainImage: '', price: 0, stock: 0 })

async function uploadMainImage(opt: any) {
  try {
    const fd = new FormData()
    fd.append('file', opt.file)
    const res = await request.post('/upload/image', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    form.mainImage = res?.url || ''
    ElMessage.success('上传成功')
  } catch (e: any) {
    ElMessage.error(e?.message || '上传失败')
  }
}

async function loadCategories() {
  try {
    const res = await request.get('/category/list')
    categories.value = Array.isArray(res) ? res : []
  } catch {
    categories.value = []
  }
}

async function loadBrands() {
  try {
    const res = await request.get('/brand/list')
    brands.value = Array.isArray(res) ? res : []
  } catch {
    brands.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/product/list', {
      params: {
        keyword: keyword.value || undefined,
        auditStatus: auditFilter.value
      }
    })
    list.value = res?.list ?? res ?? []
  } finally {
    loading.value = false
  }
}

async function audit(id: number, status: number) {
  try {
    await request.post('/admin/product/audit', { id, status })
    ElMessage.success(status === 1 ? '已通过并上架' : '已拒绝并下架')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

function openEdit(row: any) {
  form.id = row.id
  form.name = row.name
  form.categoryId = row.categoryId ?? null
  form.brandId = row.brandId ?? null
  form.mainImage = row.mainImage ?? ''
  form.price = row.price
  form.stock = row.stock
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.name = ''
  form.categoryId = null
  form.brandId = null
  form.mainImage = ''
  form.price = 0
  form.stock = 0
}

async function submitForm() {
  if (!form.id) {
    ElMessage.error('缺少商品ID，无法保存')
    return
  }
  if (!form.name) {
    ElMessage.warning('请输入商品名称')
    return
  }
  submitLoading.value = true
  try {
    await request.post('/admin/product/save', form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  load()
  loadCategories()
  loadBrands()
})
</script>

<style scoped>
.page-wrap { width: 100%; }
.tip { margin-bottom: 16px; color: #909399; font-size: 14px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.img-preview { margin-top: 8px; }
.img-row { display: flex; align-items: center; gap: 12px; width: 100%; }
</style>
