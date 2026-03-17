<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="openEdit()">新增促销</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="name" label="活动名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">{{ row.type === 'FULL_REDUCE' ? '满减' : row.type === 'PERCENT' ? '打折' : row.type || '-' }}</template>
        </el-table-column>
        <el-table-column label="规则" min-width="160">
          <template #default="{ row }">{{ ruleDesc(row) }}</template>
        </el-table-column>
        <el-table-column label="时间" width="200">
          <template #default="{ row }">{{ fmt(row.startTime) }} ~ {{ fmt(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="info">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无促销活动" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑促销' : '新增促销'" width="480px" destroy-on-close @close="resetForm">
      <el-form :model="form" label-width="100">
        <el-form-item label="活动名称"><el-input v-model="form.name" placeholder="如：满200减20" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio value="FULL_REDUCE">满减</el-radio>
            <el-radio value="PERCENT">打折</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 'FULL_REDUCE'" label="满减规则">
          <el-input-number v-model="form.fullAmount" :min="0" :precision="2" placeholder="满" style="width:120px" /> 元 减
          <el-input-number v-model="form.reduceAmount" :min="0" :precision="2" placeholder="减" style="width:120px;margin-left:8px" /> 元
        </el-form-item>
        <el-form-item v-else-if="form.type === 'PERCENT'" label="折扣">
          <el-input-number v-model="form.discountPercent" :min="1" :max="99" :precision="0" /> 折（如 9 表示 9 折）
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择开始时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择结束时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const list = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const form = reactive<Record<string, any>>({
  id: null, name: '', type: 'FULL_REDUCE', fullAmount: 200, reduceAmount: 20, discountPercent: 9,
  startTime: '', endTime: '', status: 1
})

function ruleDesc(row: any): string {
  if (row.type === 'FULL_REDUCE' && row.rules) {
    const full = row.rules?.full_amount ?? row.full_amount
    const reduce = row.rules?.reduce_amount ?? row.reduce_amount
    if (full != null && reduce != null) return `满${full}减${reduce}`
  }
  if (row.type === 'PERCENT' && (row.rules?.discount_percent != null || row.discount_percent != null)) {
    const p = row.rules?.discount_percent ?? row.discount_percent
    return `${p}折`
  }
  return '-'
}

function fmt(s: string) {
  if (!s) return '-'
  return s.replace('T', ' ').substring(0, 16)
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/merchant/promotion/list')
    list.value = Array.isArray(res) ? res : []
  } finally {
    loading.value = false
  }
}

async function openEdit(row?: any) {
  if (row) {
    const d = row.rules ? row : await request.get('/merchant/promotion/detail/' + row.id)
    form.id = d.id
    form.name = d.name
    form.type = d.type || 'FULL_REDUCE'
    form.fullAmount = parseFloat(d.rules?.full_amount) || 200
    form.reduceAmount = parseFloat(d.rules?.reduce_amount) || 20
    form.discountPercent = parseFloat(d.rules?.discount_percent) || 9
    const st = d.startTime
    const et = d.endTime
    form.startTime = st ? (typeof st === 'string' ? st.replace(' ', 'T').substring(0, 19) : '') : ''
    form.endTime = et ? (typeof et === 'string' ? et.replace(' ', 'T').substring(0, 19) : '') : ''
    form.status = d.status ?? 1
  } else {
    form.id = null
    form.name = ''
    form.type = 'FULL_REDUCE'
    form.fullAmount = 200
    form.reduceAmount = 20
    form.discountPercent = 9
    form.startTime = ''
    form.endTime = ''
    form.status = 1
  }
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.name = ''
  form.type = 'FULL_REDUCE'
  form.fullAmount = 200
  form.reduceAmount = 20
  form.discountPercent = 9
  form.startTime = ''
  form.endTime = ''
  form.status = 1
}

async function submitForm() {
  if (!form.name) {
    ElMessage.warning('请输入活动名称')
    return
  }
  if (!form.startTime || !form.endTime) {
    ElMessage.warning('请选择开始和结束时间')
    return
  }
  const rules: Record<string, string> = {}
  if (form.type === 'FULL_REDUCE') {
    rules.full_amount = String(form.fullAmount)
    rules.reduce_amount = String(form.reduceAmount)
  } else {
    rules.discount_percent = String(form.discountPercent)
  }
  submitLoading.value = true
  try {
    await request.post('/merchant/promotion/save', {
      id: form.id,
      name: form.name,
      type: form.type,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
      rules
    })
    ElMessage.success(form.id ? '保存成功' : '新增成功')
    dialogVisible.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(load)
watch(() => form.type, () => {
  if (form.type === 'FULL_REDUCE') { form.fullAmount = 200; form.reduceAmount = 20 }
  else form.discountPercent = 9
})
</script>

<style scoped>
.page-wrap { width: 100%; box-sizing: border-box; }
.toolbar { margin-bottom: 16px; }
</style>
