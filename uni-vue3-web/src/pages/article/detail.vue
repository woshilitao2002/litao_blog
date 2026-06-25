<template>
  <view class="page">
    <view v-if="loading" class="loading">加载中...</view>

    <template v-else-if="article">
      <view class="article-head">
        <text class="title">{{ article.articleTitle }}</text>
        <view class="meta">
          <text>{{ formatDate(article.createTime) }}</text>
          <text>{{ article.viewTimes || 0 }} 阅读</text>
        </view>
      </view>

      <rich-text class="content" :nodes="htmlContent" />

      <view class="like-row">
        <view class="like-btn" :class="{ active: liked }" @tap="toggleLike">
          <text>{{ liked ? '♥' : '♡' }} {{ likeCount }}</text>
        </view>
      </view>

      <view v-if="prevArticle || nextArticle" class="nav-row">
        <view v-if="prevArticle" class="nav-item" @tap="goArticle(prevArticle.id)">
          <text class="nav-label">上一篇</text>
          <text class="nav-title">{{ prevArticle.articleTitle }}</text>
        </view>
        <view v-if="nextArticle" class="nav-item" @tap="goArticle(nextArticle.id)">
          <text class="nav-label">下一篇</text>
          <text class="nav-title">{{ nextArticle.articleTitle }}</text>
        </view>
      </view>

      <view class="comment-section">
        <text class="comment-title">评论 ({{ comments.length }})</text>

        <view v-if="userStore.isLogin" class="comment-input">
          <textarea v-model="commentText" placeholder="写下你的评论..." maxlength="500" />
          <button class="btn-comment" size="mini" @tap="submitComment">发表</button>
        </view>
        <view v-else class="login-tip" @tap="goLogin">请先登录后评论</view>

        <view v-for="c in comments" :key="c.id" class="comment-item">
          <view class="c-head">
            <text class="c-name">{{ c.nickname || c.username || '匿名' }}</text>
            <text class="c-time">{{ formatRelativeTime(c.createTime) }}</text>
          </view>
          <text class="c-content">{{ c.content }}</text>
          <view class="c-actions">
            <text @tap="likeCommentItem(c)">♡ {{ c.likeCount || 0 }}</text>
            <text @tap="startReply(c)">回复</text>
          </view>
          <view v-if="c.children?.length" class="replies">
            <view v-for="r in c.children" :key="r.id" class="reply-item">
              <text class="c-name">{{ r.nickname || r.username }}</text>
              <text class="c-content">{{ r.content }}</text>
            </view>
          </view>
        </view>
      </view>
    </template>

    <EmptyState v-else text="文章不存在" />
  </view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { articleApi } from '@/api/article'
import { toggleLike as toggleLikeApi, getLikeStatus } from '@/api/like'
import { useUserStore } from '@/stores/user'
import { renderMarkdown } from '@/utils/markdown'
import { formatDate, formatRelativeTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()
const articleId = ref('')
const article = ref(null)
const prevArticle = ref(null)
const nextArticle = ref(null)
const loading = ref(true)
const comments = ref([])
const commentText = ref('')
const liked = ref(false)
const likeCount = ref(0)
const replyTarget = ref(null)

const htmlContent = computed(() =>
  article.value ? renderMarkdown(article.value.articleContent || '') : ''
)

async function loadArticle(id) {
  loading.value = true
  try {
    const res = await articleApi.getArticleDetail(id)
    if (res?.code === 200) {
      const data = res.data || {}
      article.value = data.article || data.blogArticle || data
      prevArticle.value = data.prevArticle || null
      nextArticle.value = data.nextArticle || null
      articleApi.addArticleView(id).catch(() => {})
      await fetchComments(id)
      await fetchLikeStatus(id)
    } else {
      article.value = null
    }
  } finally {
    loading.value = false
  }
}

async function fetchComments(id) {
  const res = await articleApi.getComments(id)
  comments.value = res?.data || res || []
}

async function fetchLikeStatus(id) {
  const uid = userStore.userId || 0
  const res = await getLikeStatus(1, id, uid)
  if (res?.code === 200) {
    liked.value = res.data?.isLiked || false
    likeCount.value = res.data?.likeCount || article.value?.likeTimes || 0
  }
}

async function toggleLike() {
  if (!userStore.isLogin) {
    goLogin()
    return
  }
  const res = await toggleLikeApi(1, articleId.value, userStore.userId)
  if (res?.code === 200) {
    liked.value = res.data?.isLiked ?? !liked.value
    likeCount.value = res.data?.likeCount ?? likeCount.value
  }
}

async function submitComment() {
  if (!commentText.value.trim()) return
  const payload = {
    articleId: articleId.value,
    content: commentText.value.trim(),
    userId: userStore.userId,
  }
  if (replyTarget.value) {
    await articleApi.replyComment({
      ...payload,
      parentId: replyTarget.value.id,
      replyUserId: replyTarget.value.userId,
    })
    replyTarget.value = null
  } else {
    await articleApi.addComment(payload)
  }
  commentText.value = ''
  fetchComments(articleId.value)
  uni.showToast({ title: '评论成功', icon: 'success' })
}

function startReply(c) {
  if (!userStore.isLogin) {
    goLogin()
    return
  }
  replyTarget.value = c
  commentText.value = `@${c.nickname || c.username} `
}

async function likeCommentItem(c) {
  await articleApi.likeComment(c.id)
  c.likeCount = (c.likeCount || 0) + 1
}

function goArticle(id) {
  uni.redirectTo({ url: `/pages/article/detail?id=${id}` })
}

function goLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
}

onLoad((query) => {
  articleId.value = query.id
  loadArticle(query.id)
})

watch(
  () => userStore.isLogin,
  () => {
    if (articleId.value) fetchLikeStatus(articleId.value)
  }
)
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
  padding-bottom: 60rpx;
}

.loading {
  text-align: center;
  padding: 120rpx;
  color: #a8a29e;
}

.article-head {
  margin-bottom: 32rpx;
}

.title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1c1917;
  line-height: 1.4;
  letter-spacing: 1rpx;
}

.meta {
  display: flex;
  gap: 24rpx;
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #a8a29e;
}

.content {
  background: #fff;
  padding: 32rpx;
  border-radius: 20rpx;
  font-size: 30rpx;
  line-height: 1.8;
  color: #44403c;
}

.like-row {
  display: flex;
  justify-content: center;
  margin: 40rpx 0;
}

.like-btn {
  padding: 16rpx 48rpx;
  border-radius: 40rpx;
  background: #fff;
  border: 1rpx solid #e7e5e4;
  font-size: 28rpx;
  color: #78716c;

  &.active {
    color: #c45d3e;
    border-color: #c45d3e;
  }
}

.nav-row {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-bottom: 40rpx;
}

.nav-item {
  background: #fff;
  padding: 24rpx;
  border-radius: 16rpx;
}

.nav-label {
  display: block;
  font-size: 22rpx;
  color: #a8a29e;
}

.nav-title {
  display: block;
  margin-top: 6rpx;
  font-size: 28rpx;
  color: #1c1917;
}

.comment-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
}

.comment-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  margin-bottom: 24rpx;
}

.comment-input textarea {
  width: 100%;
  min-height: 120rpx;
  padding: 16rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.btn-comment {
  margin-top: 16rpx;
  background: #c45d3e;
  color: #fff;
}

.login-tip {
  text-align: center;
  padding: 24rpx;
  color: #c45d3e;
  font-size: 28rpx;
}

.comment-item {
  padding: 24rpx 0;
  border-top: 1rpx solid #f5f5f4;
}

.c-head {
  display: flex;
  justify-content: space-between;
}

.c-name {
  font-size: 26rpx;
  font-weight: 600;
  color: #1c1917;
}

.c-time {
  font-size: 22rpx;
  color: #a8a29e;
}

.c-content {
  display: block;
  margin-top: 8rpx;
  font-size: 28rpx;
  color: #44403c;
  line-height: 1.6;
}

.c-actions {
  display: flex;
  gap: 32rpx;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #78716c;
}

.replies {
  margin-top: 16rpx;
  padding-left: 24rpx;
  border-left: 4rpx solid #f5f5f4;
}

.reply-item {
  margin-bottom: 12rpx;
}
</style>
