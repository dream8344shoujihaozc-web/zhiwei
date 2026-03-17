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
            <el-tag v-else-if="order.status === 'CANCELLED'" type="danger">已取消</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">¥{{ order.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ order.payAmount }}</el-descriptions-item>
          <el-descriptions-item v-if="order.rating != null" label="满意度">{{ order.rating }}星</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ order.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="支付时间" v-if="order.payTime">{{ order.payTime }}</el-descriptions-item>
        </el-descriptions>
        <div class="admin-ops">
          <el-button v-if="order.status === 'PENDING_PAY'" type="success" size="small" @click="markPaid">标记已支付</el-button>
          <span>修改状态：</span>
          <el-select v-model="statusVal" placeholder="选择" size="small" style="width:120px" @change="updateStatus">
            <el-option label="取消订单" value="CANCELLED" />
            <el-option label="待支付" value="PENDING_PAY" />
            <el-option label="待发货" value="PENDING_SHIP" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </div>
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header>
          <span>收货信息</span>
          <el-button type="primary" size="small" style="float:right" @click="showAddressDialog = true">修改地址</el-button>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ order.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ order.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header>
          <span>物流信息</span>
          <el-button type="primary" size="small" style="float:right" @click="showLogisticsDialog = true">更新物流</el-button>
        </template>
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

      <el-card v-if="logs && logs.length" shadow="never" class="info-card">
        <template #header><span>订单日志</span></template>
        <el-table :data="logs" border>
          <el-table-column prop="createdAt" label="时间" width="180" />
          <el-table-column prop="status" label="状态" width="120" />
          <el-table-column prop="remark" label="备注" min-width="160" />
          <el-table-column prop="operatorName" label="处理人" width="100" />
        </el-table>
      </el-card>

      <el-card shadow="never" class="info-card">
        <template #header>
          <span>退款操作</span>
        </template>
        <el-form :model="refundForm" label-width="100" style="max-width:400px">
          <el-form-item label="退款金额">
            <el-input-number v-model="refundForm.amount" :min="0" :max="order.payAmount" :precision="2" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRefund">确认退款</el-button>
          </el-form-item>
        </el-form>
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

    <el-dialog v-model="showLogisticsDialog" title="更新物流信息" width="500px">
      <el-form :model="logisticsForm" label-width="100">
        <el-form-item label="物流公司"><el-input v-model="logisticsForm.company" placeholder="如：顺丰、圆通" /></el-form-item>
        <el-form-item label="运单号"><el-input v-model="logisticsForm.trackingNo" /></el-form-item>
        <el-form-item label="物流状态"><el-input v-model="logisticsForm.status" placeholder="如：已发货、运输中" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogisticsDialog = false">取消</el-button>
        <el-button type="primary" @click="updateLogistics">确定</el-button>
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
const logs = ref<any[]>([])
const loading = ref(false)
const showAddressDialog = ref(false)
const showLogisticsDialog = ref(false)
const addressForm = reactive({ receiverName: '', receiverPhone: '', receiverAddress: '' })
const logisticsForm = reactive({ company: '', trackingNo: '', status: '' })
const refundForm = reactive({ amount: 0 })
const statusVal = ref('')

async function load() {
  if (!id.value) return
  loading.value = true
  try {
    const res = await request.get('/admin/order/detail/' + id.value)
    order.value = res?.order
    items.value = res?.items ?? []
    logistics.value = res?.logistics
    logs.value = res?.logs ?? []
    if (order.value) {
      statusVal.value = order.value.status || ''
      addressForm.receiverName = order.value.receiverName
      addressForm.receiverPhone = order.value.receiverPhone
      addressForm.receiverAddress = order.value.receiverAddress
    }
    if (logistics.value) {
      logisticsForm.company = logistics.value.company
      logisticsForm.trackingNo = logistics.value.trackingNo
      logisticsForm.status = logistics.value.status
    }
  } finally {
    loading.value = false
  }
}

async function updateAddress() {
  try {
    await request.post('/admin/order/updateAddress', { orderId: Number(id.value), ...addressForm })
    ElMessage.success('地址已更新')
    showAddressDialog.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
  }
}

async function updateLogistics() {
  try {
    await request.post('/admin/order/updateLogistics', { orderId: Number(id.value), ...logisticsForm })
    ElMessage.success('物流信息已更新')
    showLogisticsDialog.value = false
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
  }
}

async function updateStatus(val: string) {
  if (!val) return
  try {
    await request.post('/admin/order/updateStatus', { orderId: Number(id.value), status: val })
    ElMessage.success('状态已更新')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
  }
}

async function handleRefund() {
  if (!refundForm.amount || refundForm.amount <= 0) {
    ElMessage.warning('请输入退款金额')
    return
  }
  try {
    await request.post('/admin/order/refund', { orderId: Number(id.value), refundAmount: refundForm.amount })
    ElMessage.success('退款成功')
    refundForm.amount = 0
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '退款失败')
  }
}

async function markPaid() {
  try {
    await request.post('/admin/order/markPaid', { orderId: Number(id.value) })
    ElMessage.success('已标记为已支付')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; box-sizing: border-box; }
.detail-content { margin-top: 16px; }
.info-card { margin-bottom: 20px; }
.admin-ops { margin-top: 12px; padding-top: 12px; border-top: 1px solid #ebeef5; }
</style>
