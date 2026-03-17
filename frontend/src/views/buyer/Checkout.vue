<template>
  <div>
    <h2>确认订单</h2>
    <el-form :model="form" label-width="100">
      <el-form-item label="收货人"><el-input v-model="form.receiverName" /></el-form-item>
      <el-form-item label="电话"><el-input v-model="form.receiverPhone" /></el-form-item>
      <el-form-item label="地址"><el-input v-model="form.receiverAddress" type="textarea" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit" :loading="loading">提交订单</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const form = reactive({ receiverName: '', receiverPhone: '', receiverAddress: '' })
const cartList = ref<any[]>([])

async function loadCart() {
  const res = await request.get('/cart/list')
  cartList.value = res?.list ?? res ?? []
}
async function submit() {
  if (!form.receiverName || !form.receiverPhone || !form.receiverAddress) {
    ElMessage.warning('请填写收货信息')
    return
  }
  loading.value = true
  try {
    const order = await request.post('/order/create', { ...form })
    ElMessage.success('订单已生成，请支付')
    router.push('/buyer/order')
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  } finally {
    loading.value = false
  }
}
onMounted(loadCart)
</script>
