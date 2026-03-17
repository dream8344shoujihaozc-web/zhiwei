<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <h2>智能客服</h2>
      <p class="intro">输入您的问题，AI客服将为您解答。支持咨询：价格、发货、退款、DIY装机、支付等。</p>
      <div class="chat-area">
        <div v-for="(m, i) in messages" :key="i" :class="['msg-row', m.role]">
          <span class="label">{{ m.role === 'user' ? '我' : '客服' }}</span>
          <div class="bubble">{{ m.content }}</div>
        </div>
      </div>
      <div class="input-row">
        <el-input v-model="input" placeholder="输入您的问题" @keyup.enter="send" />
        <el-button type="primary" @click="send">发送</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const messages = ref<{ role: string; content: string }[]>([])
const input = ref('')

onMounted(() => {
  messages.value = [{ role: 'bot', content: '您好！我是智维智能客服，请问有什么可以帮您？' }]
})

async function send() {
  const text = input.value.trim()
  if (!text) return
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  try {
    const res = await request.post('/chat/reply', { content: text })
    messages.value.push({ role: 'bot', content: res?.reply || '抱歉，请稍后再试。' })
  } catch (_) {
    messages.value.push({ role: 'bot', content: '网络异常，请稍后再试。' })
  }
}
</script>

<style scoped>
.page-wrap { width: 100%; max-width: 640px; margin: 0 auto; }
.intro { color: #606266; font-size: 14px; margin: 12px 0 20px; }
.chat-area { min-height: 300px; max-height: 400px; overflow-y: auto; padding: 16px; background: #f5f7fa; border-radius: 8px; }
.msg-row { margin-bottom: 16px; }
.msg-row.user { text-align: right; }
.msg-row .label { font-size: 12px; color: #909399; margin: 0 8px; }
.msg-row .bubble { display: inline-block; max-width: 80%; padding: 10px 14px; border-radius: 8px; text-align: left; }
.msg-row.user .bubble { background: #409eff; color: #fff; }
.msg-row.bot .bubble { background: #fff; border: 1px solid #ebeef5; }
.input-row { display: flex; gap: 12px; margin-top: 16px; }
.input-row .el-input { flex: 1; }
</style>
