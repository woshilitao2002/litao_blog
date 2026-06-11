import { ref, computed } from 'vue'
import { getComments, addComment, replyComment } from '@/api/commentApi'
import { toggleLike } from '@/api/likeApi'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

export function useComment() {
  const userStore = useUserStore()
  const comments = ref([])
  const commentContent = ref('')

  // ---------- 当前用户 ----------
  const userInfo = computed(() => {
    if (userStore.isLogin && userStore.userInfo) {
      const u = userStore.userInfo
      return {
        id: u.id ?? 0,
        name: u.nickname || u.username || '',
        avatar: u.avatar || 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp'
      }
    }
    return { id: 0, name: '游客', avatar: 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp' }
  })

  // ---------- CRUD ----------
  const fetchComments = async (articleId) => {
    if (!articleId) return
    try {
      const response = await getComments(articleId)
      if (response?.code === 200) comments.value = response.data || []
    } catch (error) {
      console.error('获取评论失败:', error)
    }
  }

  const submitComment = async (articleId) => {
    if (!commentContent.value.trim()) {
      ElMessage.warning('评论内容不能为空')
      return false
    }
    if (!articleId) return false
    try {
      const response = await addComment({
        parentId: null,
        type: 1,
        forId: articleId,
        fromId: userInfo.value.id,
        fromName: userInfo.value.name,
        fromAvatar: userInfo.value.avatar,
        toId: null, toName: null, toAvatar: null,
        content: commentContent.value,
        thumbsUp: 0
      })
      if (response?.code == 200) {
        await fetchComments(articleId)
        commentContent.value = ''
        ElMessage.success('评论发表成功')
        return true
      }
      ElMessage.error(response?.msg || '未知错误')
    } catch (error) {
      ElMessage.error(error?.response?.data?.msg || error?.message || '发表失败')
    }
    return false
  }

  const handleReply = async (replyData, articleId) => {
    if (!replyData || !articleId) return
    try {
      const response = await replyComment({
        parentId: replyData.parentId,
        type: 1,
        forId: articleId,
        fromId: userInfo.value.id,
        fromName: userInfo.value.name,
        fromAvatar: userInfo.value.avatar,
        toId: replyData.toId,
        toName: replyData.toName,
        toAvatar: replyData.toAvatar,
        content: replyData.content,
        thumbsUp: 0
      })
      if (response?.code == 200) {
        await fetchComments(articleId)
        ElMessage.success('回复发表成功')
      } else {
        ElMessage.error(response?.msg || '回复失败')
      }
    } catch (error) {
      ElMessage.error(error?.response?.data?.msg || error?.message || '回复失败')
    }
  }

  const handleCommentLike = async (comment) => {
    try {
      const response = await toggleLike(4, comment.id, userInfo.value.id)
      if (response?.code === 200) {
        comment.thumbsUp = response.data.likeCount
        comment.isLike = response.data.isLiked
        ElMessage.success(response.data.isLiked ? '点赞成功' : '取消点赞成功')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }

  return {
    comments, commentContent, userInfo,
    fetchComments, submitComment, handleReply, handleCommentLike
  }
}
