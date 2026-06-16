import { ref, computed } from 'vue'
import { getComments, addComment, replyComment } from '@/api/commentApi'
import { toggleLike } from '@/api/likeApi'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

export function useComment(commentType = 1) {
  const userStore = useUserStore()
  const comments = ref([])
  const commentContent = ref('')
  const loadingComments = ref(false)

  const userInfo = computed(() => {
    if (userStore.isLogin && userStore.userInfo) {
      const u = userStore.userInfo
      return {
        id: u.id ?? 0,
        name: u.nickname || u.username || '',
        avatar: u.avatar || ''
      }
    }
    return { id: 0, name: '游客' + Math.random().toString(36).slice(2, 7), avatar: '' }
  })

  const fetchComments = async (articleId) => {
    if (!articleId) return
    loadingComments.value = true
    try {
      const res = await getComments(articleId)
      if (res?.code === 200) comments.value = res.data || []
    } catch (e) {
      console.error('获取评论失败:', e)
    } finally {
      loadingComments.value = false
    }
  }

  const submitComment = async (articleId) => {
    if (!userStore.isLogin) { ElMessage.warning('请先登录后再评论'); return false }
    if (!commentContent.value.trim()) { ElMessage.warning('评论内容不能为空'); return false }
    if (!articleId) return false
    try {
      const res = await addComment({
        parentId: null, type: commentType, forId: articleId,
        fromId: userInfo.value.id, fromName: userInfo.value.name, fromAvatar: userInfo.value.avatar,
        toId: null, toName: null, toAvatar: null,
        content: commentContent.value, thumbsUp: 0
      })
      if (res?.code == 200) {
        await fetchComments(articleId)
        commentContent.value = ''
        return true
      }
      ElMessage.error(res?.msg || '发表失败')
    } catch (e) {
      ElMessage.error('发表失败，请稍后重试')
    }
    return false
  }

  const handleReply = async (replyData, articleId) => {
    if (!userStore.isLogin) { ElMessage.warning('请先登录后再回复'); return }
    if (!replyData?.content?.trim() || !articleId) return
    try {
      const res = await replyComment({
        parentId: replyData.parentId, type: commentType, forId: articleId,
        fromId: userInfo.value.id, fromName: userInfo.value.name, fromAvatar: userInfo.value.avatar,
        toId: replyData.toId, toName: replyData.toName, toAvatar: replyData.toAvatar,
        content: replyData.content, thumbsUp: 0
      })
      if (res?.code == 200) {
        await fetchComments(articleId)
        ElMessage.success('回复成功')
        return true
      }
      ElMessage.error(res?.msg || '回复失败')
    } catch (e) {
      ElMessage.error('回复失败，请稍后重试')
    }
    return false
  }

  const handleCommentLike = async (comment) => {
    try {
      const res = await toggleLike(4, comment.id, userInfo.value.id)
      if (res?.code === 200) {
        comment.thumbsUp = res.data.likeCount
        comment.isLike = res.data.isLiked
      }
    } catch (e) {
      // 静默失败
    }
  }

  return {
    comments, commentContent, userInfo, loadingComments,
    fetchComments, submitComment, handleReply, handleCommentLike
  }
}
