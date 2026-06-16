<template>
  <div class="comment-item" :class="{ 'is-child': depth > 0 }">
    <!-- 主评论区 -->
    <div class="comment-body">
      <div class="cb-avatar">
        <img v-if="comment.fromAvatar" :src="getAvatar(comment.fromAvatar)" :alt="comment.fromName" />
        <span v-else class="avatar-placeholder">{{ (comment.fromName || '?')[0] }}</span>
      </div>
      <div class="cb-main">
        <!-- 顶部信息 -->
        <div class="cb-header">
          <span class="cb-name">{{ comment.fromName }}</span>
          <span class="cb-badge" v-if="comment.fromId && comment.fromId === authorId">作者</span>
          <span v-if="comment.toName" class="cb-reply-to">
            回复 <span class="cb-to-name">@{{ comment.toName }}</span>
          </span>
          <span class="cb-time">{{ timeAgo(comment.createdAt) }}</span>
          <span class="cb-ip" v-if="comment.ipAddress">{{ comment.ipAddress }}</span>
        </div>

        <!-- 内容 -->
        <div class="cb-content">{{ comment.content }}</div>

        <!-- 操作栏 -->
        <div class="cb-actions">
          <span class="cb-act" :class="{ liked: comment.isLike }" @click="$emit('like', comment)">
            <i class="iconfont icon-dianzan"></i>
            <span v-if="comment.thumbsUp" class="act-num">{{ comment.thumbsUp }}</span>
          </span>
          <span class="cb-act" @click="showForm = !showForm">
            <i class="iconfont icon-pingjia-copy"></i>
            <span v-if="comment.replyList?.length" class="act-num">{{ comment.replyList.length }}</span>
            <span class="act-text">{{ showForm ? '收起' : '回复' }}</span>
          </span>
        </div>

        <!-- 回复输入框 -->
        <div v-if="showForm" class="cb-form">
          <textarea v-model="replyContent" :placeholder="`回复 ${comment.fromName}：`" rows="3" class="cb-textarea" ref="textareaRef" />
          <div class="cb-form-bar">
            <el-tooltip content="支持 Markdown 语法" placement="top"><span class="cb-tip">😊</span></el-tooltip>
            <div class="cb-form-btns">
              <span class="cb-cancel" @click="cancelReply">取消</span>
              <el-button type="primary" size="small" :disabled="!replyContent.trim()" @click="doReply">回复</el-button>
            </div>
          </div>
        </div>

        <!-- 子回复列表 -->
        <div v-if="comment.replyList?.length" class="cb-replies">
          <span class="cb-toggle" v-if="!showReplies" @click="showReplies = true">
            展开 {{ comment.replyList.length }} 条回复 ↓
          </span>
          <template v-else>
            <CommentItem
              v-for="r in comment.replyList" :key="r.id"
              :comment="r" :depth="depth + 1" :author-id="authorId"
              @reply="d => $emit('reply', d)" @like="d => $emit('like', d)"
            />
            <span class="cb-toggle" @click="showReplies = false">收起回复 ↑</span>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'

const props = defineProps({
  comment: { type: Object, required: true },
  depth: { type: Number, default: 0 },
  authorId: { type: Number, default: null }
})
const emit = defineEmits(['reply', 'like'])

const replyContent = ref('')
const showForm = ref(false)
const showReplies = ref(false)
const textareaRef = ref(null)

const getAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return (import.meta.env.VITE_MINIO_URL || '') + url
}

const timeAgo = (t) => {
  if (!t) return ''
  const now = Date.now()
  const d = new Date(t).getTime()
  const diff = Math.floor((now - d) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
  return new Date(t).toLocaleDateString()
}

const doReply = () => {
  if (!replyContent.value.trim()) return
  emit('reply', {
    parentId: props.comment.id,
    toId: props.comment.fromId,
    toName: props.comment.fromName,
    toAvatar: props.comment.fromAvatar,
    content: replyContent.value
  })
  replyContent.value = ''
  showForm.value = false
}

const cancelReply = () => {
  replyContent.value = ''
  showForm.value = false
}

defineExpose({ focusInput: () => { showForm.value = true; nextTick(() => textareaRef.value?.focus()) } })
</script>

<style lang="scss" scoped>
.comment-item {
  .comment-body { display: flex; gap: 12px; padding: 16px 0;
    & + & { border-top: 1px solid var(--el-border-color-lighter); }
  }
  &.is-child {
    border: none;
    .comment-body { padding: 12px 0 12px 16px; margin-left: 44px; border-left: 2px solid var(--el-border-color-lighter); }
  }
}
.cb-avatar {
  width: 36px; height: 36px; border-radius: 50%; overflow: hidden; flex-shrink: 0;
  img { width: 100%; height: 100%; object-fit: cover; }
}
.avatar-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  background: var(--el-fill-color); color: var(--el-text-color-secondary); font-size: 14px; font-weight: 600;
}
.cb-main { flex: 1; min-width: 0; }
.cb-header {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap; margin-bottom: 6px;
  font-size: 13px;
}
.cb-name { font-weight: 600; color: #eb7340; }
.cb-badge {
  font-size: 11px; background: var(--theme-primary, #00a870); color: #fff;
  padding: 1px 6px; border-radius: 10px;
}
.cb-reply-to { color: var(--el-text-color-secondary); }
.cb-to-name { color: #409eff; }
.cb-time, .cb-ip { color: var(--el-text-color-placeholder); font-size: 12px; }
.cb-content { font-size: 14px; color: var(--el-text-color-primary); line-height: 1.7; word-break: break-word; margin-bottom: 8px; }
.cb-actions { display: flex; gap: 20px; }
.cb-act { display: inline-flex; align-items: center; gap: 4px; cursor: pointer; font-size: 13px; color: var(--el-text-color-secondary); user-select: none; &:hover { color: var(--theme-primary, #00a870); } &.liked { color: #e74c3c; } }
.act-num { font-size: 12px; }
.act-text { font-size: 12px; }

.cb-form { margin-top: 10px; }
.cb-textarea {
  width: 100%; padding: 10px; border: 1px solid var(--el-border-color); border-radius: 6px;
  font-size: 13px; font-family: inherit; resize: vertical; background: var(--el-bg-color);
  color: var(--el-text-color-primary);
  &:focus { outline: none; border-color: var(--theme-primary, #00a870); box-shadow: 0 0 0 2px rgba(0,168,112,.1); }
}
.cb-form-bar { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.cb-tip { font-size: 16px; }
.cb-form-btns { display: flex; align-items: center; gap: 10px; }
.cb-cancel { font-size: 13px; color: var(--el-text-color-secondary); cursor: pointer; &:hover { color: var(--el-text-color-primary); } }

.cb-toggle {
  display: inline-block; font-size: 13px; color: var(--theme-primary, #00a870); cursor: pointer;
  padding: 6px 0; user-select: none;
  &:hover { text-decoration: underline; }
}
</style>
