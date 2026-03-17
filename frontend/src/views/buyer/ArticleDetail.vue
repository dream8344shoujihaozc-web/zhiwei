<template>
  <div class="page-wrap" v-loading="loading">
    <el-button link class="back-btn" @click="$router.back()">返回</el-button>
    <div v-if="article" class="article-content">
      <div class="article-body">
        <h1 class="article-title">{{ article.title }}</h1>
        <p class="meta">{{ article.createdAt ? article.createdAt.substring(0, 16) : '' }}</p>
        <div class="content" v-html="article.content || ''"></div>
      </div>
      <div class="comment-block">
        <el-divider />
        <h3 class="comment-title">评论</h3>
        <div v-if="userStore.token" class="comment-form">
          <el-input v-model="commentContent" type="textarea" :rows="3" placeholder="发表评论" />
          <el-button type="primary" size="small" @click="addComment" style="margin-top:8px">提交</el-button>
        </div>
        <p v-else class="login-tip">登录后可发表评论</p>
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <span class="user">用户{{ c.userId }}</span>
            <span class="time">{{ c.createdAt ? c.createdAt.substring(0, 16) : '' }}</span>
            <p class="text">{{ c.content }}</p>
          </div>
        </div>
        <el-empty v-if="!loading && comments.length === 0" description="暂无评论" :image-size="60" />
      </div>
    </div>
    <el-empty v-else-if="!loading" description="文章不存在" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const id = computed(() => route.params.id)
const article = ref<any>(null)
const comments = ref<any[]>([])
const commentContent = ref('')
const loading = ref(false)

async function load() {
  if (!id.value) return
  loading.value = true
  try {
    article.value = await request.get('/article/detail/' + id.value)
    comments.value = await request.get('/comment/list', { params: { articleId: id.value } }) || []
  } catch (_) {
    article.value = null
    comments.value = []
  } finally {
    loading.value = false
  }
}

async function addComment() {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await request.post('/comment/add', { articleId: Number(id.value), content: commentContent.value })
    ElMessage.success('评论成功')
    commentContent.value = ''
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '评论失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page-wrap { width: 100%; max-width: 800px; margin: 0 auto; }
.back-btn { color: #303133; }
.back-btn:hover { color: #409eff; }
.article-content { margin-top: 16px; }
.article-body {
  background: #ffffff;
  color: #303133;
  padding: 24px 28px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,.08);
}
.article-title { margin: 0 0 12px; font-size: 24px; font-weight: 600; color: #303133; }
.meta { margin: 0 0 20px; color: #303133; font-size: 14px; }
.content { font-size: 15px; line-height: 1.8; color: #303133 !important; }
.content :deep(img) { max-width: 100%; height: auto; }
.content :deep(p),
.content :deep(li),
.content :deep(span),
.content :deep(td),
.content :deep(th),
.content :deep(div),
.content :deep(label) { color: #303133 !important; }
.content :deep(h2),
.content :deep(h3),
.content :deep(h4) { color: #303133 !important; margin: 1em 0 0.5em; }
.content :deep(ul),
.content :deep(ol) { padding-left: 1.5em; }
.content :deep(table) { border-collapse: collapse; width: 100%; }
.content :deep(td),
.content :deep(th) { border: 1px solid #dcdfe6; padding: 8px 12px; color: #303133 !important; }
.comment-block {
  background: #ffffff;
  color: #303133;
  padding: 24px 28px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,.08);
  margin-top: 16px;
}
.comment-title { color: #303133; margin: 0 0 12px; font-weight: 600; }
.comment-form { margin: 16px 0; }
.comment-form :deep(.el-textarea__inner) { color: #303133; }
.comment-list { margin-top: 16px; }
.comment-item { padding: 12px 0; border-bottom: 1px solid #ebeef5; color: #303133; }
.comment-item .user { font-weight: 500; margin-right: 12px; color: #303133; }
.comment-item .time { font-size: 12px; color: #303133; }
.comment-item .text { margin: 8px 0 0; color: #303133; }
.login-tip { color: #303133; font-size: 14px; }
.comment-block :deep(.el-empty__description) { color: #303133; }
.comment-block :deep(.el-divider__text) { color: #303133; background: #fff; }
</style>
