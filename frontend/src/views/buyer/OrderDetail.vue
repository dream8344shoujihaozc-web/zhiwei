<template>
  <div class="page-wrap" v-loading="loading">
    <el-button link @click="$router.back()">返回</el-button>
    <div v-if="order" class="detail-content">
      <el-card shadow="never" class="info-card">
        <template #header><span>订单信息</span></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag v-if="order.status === 'PENDING_PAY'" type="info">待支付</el-tag>
            <el-tag v-else-if="order.status === 'PAID' || order.status === 'PENDING_SHIP'" type="warning">待发货</el-tag>
            <el-tag v-else-if="order.status === 'SHIPPED'" type="primary">已发货</el-tag>
            <el-tag v-else-if="order.status === 'COMPLETED'" type="success">已完成</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">¥{{ order.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ order.payAmount }}</el-descriptions-item>
          <el-descriptions-item v-if="order.discountAmount != null && Number(order.discountAmount) > 0" label="退款金额">¥{{ order.discountAmount }}</el-descriptions-item>
          <el-descriptions-item v-if="order.rating != null" label="满意度">{{ order.rating }}星</el-descriptions-item>
        </el-descriptions>
        <div v-if="order.status === 'PENDING_PAY'" class="pay-area">
          <el-button type="success" @click="pay">立即支付（模拟）</el-button>
        </div>
        <div v-if="order.status === 'SHIPPED' || order.status === 'COMPLETED'" class="rating-area">
          <span>订单满意度：</span>
          <el-rate v-if="order.rating == null" v-model="ratingVal" :max="5" @change="submitRating" />
          <el-rate v-else v-model="ratingVal" :max="5" disabled />
        </div>
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header>
          <span>收货信息</span>
          <el-button v-if="order.status !== 'SHIPPED' && order.status !== 'COMPLETED'" type="primary" size="small" style="float:right" @click="showAddressDialog = true">修改地址</el-button>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ order.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ order.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header><span>物流信息</span></template>
        <div v-if="logistics">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="物流公司">{{ logistics.company }}</el-descriptions-item>
            <el-descriptions-item label="运单号">{{ logistics.trackingNo }}</el-descriptions-item>
            <el-descriptions-item label="物流状态">{{ logistics.status }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ logistics.updatedAt }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <el-empty v-else description="暂无物流信息" :image-size="80" />
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header><span>商品列表</span></template>
        <el-table :data="items" border>
          <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="total" label="小计" width="100">
            <template #default="{ row }">¥{{ row.total }}</template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-dialog v-model="showAddressDialog" title="修改收货地址" width="500px">
      <el-form :model="addressForm" label-width="100">
        <el-form-item label="收货人"><el-input v-model="addressForm.receiverName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="addressForm.receiverPhone" /></el-form-item>
        <el-form-item label="收货地址"><el-input v-model="addressForm.receiverAddress" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="updateAddress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const id = computed(() => route.params.id)
const order = ref<any>(null)
const items = ref<any[]>([])
const logistics = ref<any>(null)
const loading = ref(false)
const showAddressDialog = ref(false)
const addressForm = reactive({ receiverName: '', receiverPhone: '', receiverAddress: '' })
const ratingVal = ref(0)

async function load() {
  if (!id.value) return
  loading.value = true
  try {
    const res = await request.get('/order/detail/' + id.value)
    order.value = res?.order
    items.value = res?.items ?? []
    logistics.value = res?.logistics
    ratingVal.value = order.value?.rating ?? 0
    if (order.value) {
      addressForm.receiverName = order.value.receiverName
      addressForm.receiverPhone = order.value.receiverPhone
      addressForm.receiverAddress = order.value.receiverAddress
    }
  } finally {
    loading.value = false
  }
}

async function updateAddress() {
  try {
    await request.post('/order/updateAddress', { orderId: id.value, ...addressForm })
    ElMessage.success('地址已更新')
    showAddressDialog.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
  }
}

async function submitRating(val: number) {
  if (!val || !id.value) return
  try {
    await request.post('/order/rating', { orderId: id.value, rating: val })
    ElMessage.success('感谢您的评价')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '评价失败')
  }
}

async function pay() {
  if (!id.value) return
  try {
    await request.post('/pay/create', { orderId: Number(id.value), channel: 'MOCK' })
    ElMessage.success('支付成功（模拟）')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '支付失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; max-width: 960px; margin: 0 auto; box-sizing: border-box; }
.detail-content { margin-top: 16px; }
.info-card { margin-bottom: 20px; }
.pay-area { margin-top: 12px; }
.rating-area { margin-top: 12px; padding-top: 12px; border-top: 1px solid #ebeef5; }
</style>
