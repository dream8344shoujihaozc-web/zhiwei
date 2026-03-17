<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="openEdit()">新增商品</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column label="图片" width="70">
          <template #default="{ row }">
            <el-image v-if="row.mainImage" :src="row.mainImage" style="width:40px;height:40px" fit="cover" />
            <span v-else class="no-pic">无图</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="90" show-overflow-tooltip />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="auditStatus" label="审核" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDel(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无商品，请新增" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="920px" top="5vh" destroy-on-close @close="resetForm" class="product-dialog">
      <el-form :model="form" label-width="90">
        <el-form-item label="名称"><el-input v-model="form.name" placeholder="商品名称" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" placeholder="商品副标题（选填）" clearable /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌">
          <el-select v-model="form.brandId" placeholder="可选品牌" clearable style="width:100%">
            <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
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
        <el-form-item label="商品详情">
          <el-radio-group v-model="detailMode" size="small" style="margin-bottom:8px">
            <el-radio-button label="md">Markdown（推荐，可插图）</el-radio-button>
            <el-radio-button label="html">HTML</el-radio-button>
          </el-radio-group>
          <p class="detail-hint">
            Markdown：工具栏可上传图片，或写 <code>![](图片地址)</code>。HTML：写入合法片段即可（脚本等会被过滤）。
          </p>
          <MdEditor
            v-if="detailMode === 'md'"
            v-model="form.detail"
            :toolbars="mdToolbars"
            style="height: 380px"
            language="zh-CN"
            @onUploadImg="onDetailUploadImg"
          />
          <el-input
            v-else
            v-model="form.detail"
            type="textarea"
            :rows="16"
            placeholder="粘贴 HTML 片段，例如 &lt;p&gt;…&lt;/p&gt;、&lt;img src=&quot;…&quot;&gt;"
          />
        </el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="DIY配件类型">
          <el-select v-model="form.diyTemplateIds" multiple placeholder="勾选后该商品可在DIY装机中选择" clearable style="width:100%">
            <el-option v-for="t in diyTemplates" :key="t.id" :label="t.name" :value="t.id" />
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
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

const detailMode = ref<'md' | 'html'>('md')
const mdToolbars = [
  'bold', 'underline', 'italic', '-', 'title', 'strikeThrough', 'sub', 'sup', 'quote', 'unorderedList', 'orderedList',
  '-', 'codeRow', 'code', 'link', 'image', 'table', '-', 'revoke', 'next', 'save', '=', 'prettier', 'pageFullscreen', 'fullscreen'
]

async function onDetailUploadImg(files: File[], callback: (urls: string[]) => void) {
  const urls: string[] = []
  for (const file of files) {
    try {
      const fd = new FormData()
      fd.append('file', file)
      const res = await request.post('/upload/image', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      if (res?.url) urls.push(res.url)
    } catch (e: any) {
      ElMessage.error(e?.message || '详情图上传失败')
    }
  }
  callback(urls)
}

const list = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const categories = ref<any[]>([])
const diyTemplates = ref<any[]>([])
const brands = ref<any[]>([])
const form = reactive<Record<string, any>>({ id: null, name: '', subtitle: '', categoryId: null, brandId: null, mainImage: '', detail: '', price: 0, stock: 0, diyTemplateIds: [] })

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
  } catch (_) {
    categories.value = []
  }
}
async function loadDiyTemplates() {
  try {
    const res = await request.get('/diy/templates')
    diyTemplates.value = Array.isArray(res) ? res : []
  } catch (_) {
    diyTemplates.value = []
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
    const res = await request.get('/merchant/product/list')
    list.value = res?.list ?? res ?? []
  } finally {
    loading.value = false
  }
}

async function openEdit(row?: any) {
  if (row) {
    form.id = row.id
    form.name = row.name
    form.subtitle = row.subtitle ?? ''
    form.categoryId = row.categoryId ?? null
    form.brandId = row.brandId ?? null
    form.mainImage = row.mainImage ?? ''
    const d0 = String(row.detail || '')
    if (d0.includes('<!--zhiwei:html-->')) {
      detailMode.value = 'html'
      form.detail = d0.replace(/^\s*<!--zhiwei:html-->\s*\n?/i, '').trim()
    } else {
      detailMode.value = d0.trim().startsWith('<') && /<\s*\w+[\s>/]/i.test(d0) ? 'html' : 'md'
      form.detail = d0
    }
    form.price = row.price
    form.stock = row.stock
    form.diyTemplateIds = Array.isArray(row.diyTemplateIds) ? [...row.diyTemplateIds] : []
    if (row.id && (row.detail === undefined || row.detail === null)) {
      try {
        const full = await request.get('/product/detail/' + row.id)
        if (full?.detail != null) {
          const fd = String(full.detail)
          if (fd.includes('<!--zhiwei:html-->')) {
            detailMode.value = 'html'
            form.detail = fd.replace(/^\s*<!--zhiwei:html-->\s*\n?/i, '').trim()
          } else {
            form.detail = fd
            detailMode.value = fd.trim().startsWith('<') && /<\s*\w+[\s>/]/i.test(fd) ? 'html' : 'md'
          }
        }
        if (full?.subtitle != null) form.subtitle = full.subtitle
      } catch (_) {}
    }
  } else {
    form.id = null
    form.name = ''
    form.subtitle = ''
    form.categoryId = null
    form.brandId = null
    form.mainImage = ''
    form.detail = ''
    detailMode.value = 'md'
    form.price = 0
    form.stock = 0
    form.diyTemplateIds = []
  }
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.name = ''
  form.subtitle = ''
  form.categoryId = null
  form.brandId = null
  form.mainImage = ''
  form.detail = ''
  detailMode.value = 'md'
  form.price = 0
  form.stock = 0
  form.diyTemplateIds = []
}

async function submitForm() {
  if (!form.name) {
    ElMessage.warning('请输入商品名称')
    return
  }
  submitLoading.value = true
  try {
    const payload = { ...form, detail: detailMode.value === 'html' ? '<!--zhiwei:html-->\n' + form.detail : form.detail }
    await request.post('/merchant/product/save', payload)
    ElMessage.success(form.id ? '保存成功' : '新增成功')
    dialogVisible.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

async function handleDel(id: number) {
  await ElMessageBox.confirm('确定删除该商品？', '提示', { type: 'warning' })
  try {
    await request.post('/merchant/product/delete', { id })
    ElMessage.success('已删除')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '删除失败')
  }
}

onMounted(() => {
  load()
  loadCategories()
  loadDiyTemplates()
  loadBrands()
})
</script>

<style scoped>
.page-wrap { width: 100%; box-sizing: border-box; }
.toolbar { margin-bottom: 16px; }
.no-pic { font-size: 12px; color: #909399; }
.img-preview { margin-top: 8px; }
.img-row { display: flex; align-items: center; gap: 12px; width: 100%; }
.detail-hint { margin: 0 0 8px; font-size: 12px; color: #909399; line-height: 1.5; }
.detail-hint code { background: #f4f4f5; padding: 0 4px; border-radius: 4px; }
</style>
<style>
.product-dialog .el-dialog__body { padding-top: 8px; }
</style>
