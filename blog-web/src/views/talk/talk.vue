<template>
  <HeaderHome />
  <div class="talk-container">
    <h2 class="page-title">说说</h2>
    <div class="talk-content" v-loading="loading">
      <div class="talk-list" v-if="talks.length > 0">
        <div class="talk-item" v-for="talk in talks" :key="talk.id">
          <div class="talk-header">
            <div class="user-info">
              <img v-img-lazy="getAvatarUrl()" :alt="store.blogConfig.blogName" class="user-avatar">
              <div>
                <h3 class="username">{{ store.blogConfig.blogName }}</h3>
                <p class="talk-time">{{ formatTime(talk.createdTime) }}</p>
              </div>
            </div>
          </div>
          <div class="talk-body">
            <p class="talk-text">{{ talk.content }}</p>
            <div class="talk-images" v-if="talk.photoUrls && talk.photoUrls.length">
              <img v-img-lazy="getImgUrl(img)" :alt="`说说图片${index+1}`" class="talk-image"
                v-for="(img, index) in talk.photoUrls" :key="index"
                @click="openImagePreview(index, talk.photoUrls)">
            </div>
          </div>
          <div class="talk-footer">
            <div class="talk-actions">
              <button class="action-btn" :class="{ liked: talk.isLiked }" @click="handleLike(talk)">
                <i class="iconfont icon-dianzan"></i>
                <span class="count">{{ talk.likeTimes || 0 }}</span>
              </button>
              <button class="action-btn" @click="toggleComments(talk)">
                <i class="iconfont icon-pingjia-copy"></i>
                <span class="count">{{ talk.comments?.length || talk.commentCount || 0 }}</span>
              </button>
            </div>
            <!-- 评论区 -->
            <div v-if="talk.showComments" class="talk-comments">
              <CommentInput :user-avatar="avatarUrl" :user-name="userName" @submit="c => onCommentSubmit(c, talk)" />
              <div class="comment-list" v-if="talk.comments?.length" v-loading="talk.commentLoading">
                <CommentItem
                  v-for="c in talk.comments" :key="c.id" :comment="c"
                  :author-id="0" @reply="r => handleReply(r, talk)" @like="handleCommentLike"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && talks.length === 0" class="empty-state">
        <span>暂无说说，快去分享你的生活吧~</span>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <Teleport to="body">
      <div class="image-preview-overlay" v-if="preview.visible" @click="closePreview" @wheel.prevent @touchmove.prevent>
        <button class="preview-close-btn" @click.stop="closePreview">&times;</button>
        <button v-if="preview.list.length > 1 && preview.index > 0" class="preview-arrow preview-prev" @click.stop="switchImage(-1)">&#8249;</button>
        <img :src="preview.currentUrl" :alt="`预览图${preview.index+1}`" class="preview-image" @click.stop>
        <button v-if="preview.list.length > 1 && preview.index < preview.list.length - 1" class="preview-arrow preview-next" @click.stop="switchImage(1)">&#8250;</button>
        <div class="preview-counter">{{ preview.index + 1 }} / {{ preview.list.length }}</div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive, getCurrentInstance, computed } from 'vue'
import { getTalkList } from '@/api/talkApi'
import { toggleLike, batchGetLikeStatus } from '@/api/likeApi'
import { getComments, addComment, replyComment } from '@/api/commentApi'
import { useBlogStore } from '../../stores/blog'
import { useUserStore } from '@/stores/user'
import { useComment } from '@/composables/useComment'
import CommentItem from '@/components/CommentItem.vue'
import CommentInput from '@/components/comment/CommentInput.vue'

const store = useBlogStore()
const userStore = useUserStore()
const { proxy } = getCurrentInstance()
const talks = ref([])
const loading = ref(true)

const preview = reactive({
  visible: false, currentUrl: '', list: [], index: 0,
})

const getImgUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return proxy.urlConfig.getUrl(path)
}
const getAvatarUrl = () => {
  console.log(proxy.urlConfig.getUrl(store.blogConfig.avatarBg) ,"说说111");

  return store.blogConfig?.avatarBg ? proxy.urlConfig.getUrl(store.blogConfig.avatarBg) : ''
}
const formatTime = (date) => {
  if (!date) return ''
  return proxy.dateFormatYmd(date, 'YYYY年MM月DD日 HH:mm')
}

const param = reactive({ pageNum: 1, pageSize: 10 })

// ====== 评论（type=2 说说） ======
const { userInfo, handleReply: doReply, handleCommentLike } = useComment(2)
const avatarUrl = computed(() => {
  const a = userInfo.value?.avatar
  if (!a) return ''; if (a.startsWith('http')) return a
  return (import.meta.env.VITE_MINIO_URL || '') + a
})
const userName = computed(() => userInfo.value?.name || '')

const toggleComments = async (talk) => {
  talk.showComments = !talk.showComments
  if (talk.showComments && !talk.comments) {
    talk.commentLoading = true
    try {
      const res = await getComments(talk.id, 2)
      talk.comments = res?.code === 200 ? (res.data || []) : []
    } finally { talk.commentLoading = false }
  }
}

const onCommentSubmit = async (content, talk) => {
  if (!userStore.isLogin) { ElMessage.warning('请先登录后再评论'); return }
  if (!content.trim()) return
  try {
    const res = await addComment({
      parentId: null, type: 2, forId: talk.id,
      fromId: userInfo.value.id, fromName: userInfo.value.name, fromAvatar: userInfo.value.avatar,
      toId: null, toName: null, toAvatar: null,
      content, thumbsUp: 0
    })
    if (res?.code == 200) {
      const r = await getComments(talk.id, 2)
      talk.comments = r?.code === 200 ? (r.data || []) : []
      ElMessage.success('评论成功')
    }
  } catch { ElMessage.error('评论失败') }
}

const handleReply = async (replyData, talk) => {
  if (!userStore.isLogin) { ElMessage.warning('请先登录后再回复'); return }
  try {
    const res = await replyComment({
      parentId: replyData.parentId, type: 2, forId: talk.id,
      fromId: userInfo.value.id, fromName: userInfo.value.name, fromAvatar: userInfo.value.avatar,
      toId: replyData.toId, toName: replyData.toName, toAvatar: replyData.toAvatar,
      content: replyData.content, thumbsUp: 0
    })
    if (res?.code == 200) {
      const r = await getComments(talk.id, 2)
      talk.comments = r?.code === 200 ? (r.data || []) : []
    }
  } catch { ElMessage.error('回复失败') }
}

// ====== 点赞（type=2 说说） ======
const handleLike = async (talk) => {

  if (!userStore.isLogin) { ElMessage.warning('请先登录后再点赞'); return }
  try {
    const res = await toggleLike(2, talk.id, userStore.userInfo?.id || 0)
    if (res?.code === 200) {
      talk.likeTimes = res.data?.likeCount ?? 0
      talk.isLiked = res.data?.isLiked ?? false
      ElMessage.success(res.data?.isLiked ? '点赞成功' : '已取消点赞')
    } else {
      ElMessage.error(res?.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败，请检查网络连接')
  }
}

// 初始加载时批量查询点赞状态
const loadLikeStatus = async () => {
  if (!userStore.isLogin || talks.value.length === 0) return
  try {
    const ids = talks.value.map(t => t.id)
    const res = await batchGetLikeStatus(2, ids, userStore.userInfo?.id || 0)
    if (res?.code === 200 && res.data?.statusMap) {
      talks.value.forEach(t => {
        const s = res.data.statusMap[t.id]
        if (s) { t.likeTimes = s.likeCount; t.isLiked = s.isLiked }
      })
    }
  } catch (e) { /* 静默失败 */ }
}

const init = async () => {
  try {
    loading.value = true
    const res = await getTalkList(param)
    talks.value = res?.data?.records || []
    await loadLikeStatus()
    // 加载评论数
    for (const t of talks.value) {
      getComments(t.id, 2).then(r => {
        if (r?.code === 200) t.comments = r.data || []
      }).catch(() => {})
    }
  } catch (error) {
    console.error("获取说说列表失败:", error)
    talks.value = []
  } finally { loading.value = false }
}

// ====== 图片预览 ======
const openImagePreview = (index, photoUrls) => {
  preview.list = photoUrls.map(url => getImgUrl(url))
  preview.index = index
  preview.currentUrl = preview.list[index]
  preview.visible = true
  document.body.style.overflow = 'hidden'
}
const closePreview = () => { preview.visible = false; document.body.style.overflow = '' }
const switchImage = (direction) => {
  const newIndex = preview.index + direction
  if (newIndex >= 0 && newIndex < preview.list.length) {
    preview.index = newIndex
    preview.currentUrl = preview.list[newIndex]
  }
}
const handleKeydown = (e) => {
  if (!preview.visible) return
  if (e.key === 'Escape') closePreview()
  if (e.key === 'ArrowLeft') switchImage(-1)
  if (e.key === 'ArrowRight') switchImage(1)
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
  if (!store.blogConfig?.id) store.initBlogData()
  init()
})
onUnmounted(() => window.removeEventListener('keydown', handleKeydown))
</script>

<style scoped lang="scss">
.talk-container { max-width: 800px; margin: 0 auto; padding: 20px; }
.page-title { text-align: center; margin-bottom: 30px; color: var(--font-color, #333); font-size: 24px; font-weight: 600;
  &::after { content: ''; display: block; width: 50px; height: 3px; background: linear-gradient(90deg, #409eff, #66b1ff); margin: 12px auto 0; border-radius: 2px; }
}
.talk-list { display: flex; flex-direction: column; gap: 20px; }
.talk-item { background: white; border-radius: 12px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,.06); transition: all .3s; &:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(0,0,0,.1); } }
.talk-header { margin-bottom: 16px; }
.user-info { display: flex; align-items: center; gap: 14px; }
.user-avatar { width: 46px; height: 46px; border-radius: 50%; object-fit: cover; border: 2px solid #ecf5ff; }
.username { margin: 0; font-size: 16px; font-weight: 600; color: var(--font-color, #333); }
.talk-time { margin: 4px 0 0; font-size: 13px; color: #999; }
.talk-body { margin-bottom: 16px; }
.talk-text { margin: 0 0 12px; line-height: 1.8; color: #444; font-size: 15px; white-space: pre-wrap; word-break: break-word; }
.talk-images { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 10px; max-width: 100%; }
.talk-image { width: 100%; aspect-ratio: 1; object-fit: cover; border-radius: 8px; cursor: pointer; transition: all .3s; &:hover { opacity: .85; transform: scale(1.03); } }
.talk-footer { border-top: 1px solid #f0f0f0; padding-top: 14px; }
.talk-actions { display: flex; gap: 16px; }
.action-btn { background: none; border: none; cursor: pointer; display: flex; align-items: center; gap: 4px; color: #999; transition: all .3s; padding: 6px 12px; border-radius: 6px; font-size: 14px;
  &:hover { color: #409eff; background-color: #ecf5ff; }
  &.liked { color: #e74c3c; }
  .count { font-size: 13px; font-weight: 500; }
}
.talk-comments { margin-top: 16px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
.comment-list { margin-top: 12px; }
.empty-state { text-align: center; padding: 60px 20px; color: #999; font-size: 15px; }

.image-preview-overlay { position: fixed; z-index: 10000; left: 0; top: 0; width: 100vw; height: 100vh; background-color: rgba(0,0,0,.92); display: flex; align-items: center; justify-content: center; cursor: zoom-out; }
.preview-close-btn { position: fixed; top: 20px; right: 30px; background: none; border: none; color: #fff; font-size: 42px; line-height: 1; cursor: pointer; z-index: 10; transition: all .3s; &:hover { transform: rotate(90deg) scale(1.15); color: #409eff; } }
.preview-image { max-width: 92vw; max-height: 88vh; object-fit: contain; border-radius: 4px; animation: previewZoomIn .25s ease; cursor: default; user-select: none; }
@keyframes previewZoomIn { from { transform: scale(.9); opacity: 0; } to { transform: scale(1); opacity: 1; } }
.preview-arrow { position: fixed; top: 50%; transform: translateY(-50%); width: 52px; height: 52px; border: none; border-radius: 50%; background: rgba(255,255,255,.12); color: #fff; font-size: 28px; line-height: 1; cursor: pointer; transition: all .3s; backdrop-filter: blur(6px); &:hover { background: rgba(64,158,255,.75); transform: translateY(-50%) scale(1.12); } }
.preview-prev { left: 24px; }
.preview-next { right: 24px; }
.preview-counter { position: fixed; bottom: 24px; left: 50%; transform: translateX(-50%); color: rgba(255,255,255,.7); font-size: 14px; background: rgba(0,0,0,.5); padding: 5px 16px; border-radius: 20px; letter-spacing: 1px; }
</style>
