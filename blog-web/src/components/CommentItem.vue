<template>
  <div class="comment-item">
    <!-- 主评论 -->
    <div class="comment-main">
      <!-- 评论头部 -->
      <div class="comment-header">
        <div class="comment-avatar">
          <img v-if="comment.from_avatar" v-img-lazy="getImageUrl(comment.from_avatar)" :alt="comment.from_name" />
          <i v-else class="iconfont icon-yonghu"></i>
        </div>
        <div class="comment-meta">
          <div class="comment-author">
            {{ comment.from_name }}
            <span class="author-badge" v-if="comment.from_id === articleAuthorId">作者</span>
          </div>
          <div class="comment-time">{{ comment.createdAt }}</div>
          <div class="comment-location" v-if="comment.ipAddress">
            <i class="iconfont icon-dingwei"></i> {{ comment.ipAddress }}
          </div>
        </div>
        <div class="comment-actions">
          <button 
            class="action-btn reply-btn"
            @click="toggleReply"
          >
            {{ replyingTo === comment.id ? '取消' : '回复' }}
          </button>
          <button 
            class="action-btn like-btn"
            @click="$emit('like', comment)"
            :class="{ 'is-liked': comment.isLike }"
          >
            <i class="iconfont" :class="comment.isLike ? 'icon-icon' : 'icon-like'"></i> {{ comment.thumbsUp || comment.thumbs_up || 0 }}
          </button>
        </div>
      </div>

      <!-- 评论内容 -->
      <div class="comment-content">
        <div v-if="comment.to_name" class="reply-info">
          @{{ comment.to_name }}
        </div>
        <div class="comment-text" v-html="comment.content"></div>
      </div>

      <!-- 回复表单 -->
      <div v-if="replyingTo === comment.id" class="reply-form">
        <div class="reply-input-wrapper">
          <textarea 
            v-model="replyContent" 
            :placeholder="`回复 ${comment.from_name}...`"
            rows="2"
            class="reply-input"
          ></textarea>
          <div class="reply-actions">
            <button class="cancel-btn" @click="cancelReply">取消</button>
            <button 
              class="submit-btn"
              @click="submitReply"
              :disabled="!replyContent.trim()"
            >
              回复
            </button>
          </div>
        </div>
      </div>

      <!-- 展开/收起回复 -->
      <div v-if="comment.replyList && comment.replyList.length > 0" class="comment-footer">
        <button 
          class="expand-btn"
          @click="toggleReplies"
        >
          <i class="iconfont" :class="showReplies ? 'icon-arrow-up' : 'icon-arrow-down'"></i>
          {{ showReplies ? '收起' : '展开' }} {{ comment.replyList.length }} 条回复
        </button>
      </div>
    </div>

    <!-- 回复列表 -->
    <div v-if="showReplies && comment.replyList && comment.replyList.length > 0" class="reply-list">
      <CommentItem
        v-for="reply in comment.replyList"
        :key="reply.id"
        :comment="reply"
        :article-author-id="articleAuthorId"
        :user-info="userInfo"
        :replying-to="replyingTo"
        @reply="onReply"
        @like="$emit('like', $event)"
        class="reply-item"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import urlConfig from '@/utils/urlConfig.js';

const props = defineProps({
  comment: {
    type: Object,
    required: true
  },
  articleAuthorId: {
    type: Number,
    default: null
  },
  userInfo: {
    type: Object,
    default: () => ({ id: 0, name: '', avatar: '' })
  },
  replyingTo: {
    type: Number,
    default: null
  }
});

const emit = defineEmits(['reply', 'like']);

const replyContent = ref('');
const showReplies = ref(true);

// 监听replyingTo变化，关闭其他回复表单
watch(() => props.replyingTo, (newVal) => {
  if (newVal !== props.comment.id) {
    replyContent.value = '';
  }
});

const getImageUrl = (url) => {
  if (!url) return '';
  return urlConfig.getUrl(url);
};

const toggleReply = () => {
  if (props.replyingTo === props.comment.id) {
    emit('reply', null);
  } else {
    emit('reply', props.comment.id);
  }
};

const cancelReply = () => {
  replyContent.value = '';
  emit('reply', null);
};

const submitReply = () => {
  if (!replyContent.value.trim()) return;
  
  const replyData = {
    parentId: props.comment.id,
    toId: props.comment.from_id,
    toName: props.comment.from_name,
    toAvatar: props.comment.from_avatar,
    content: replyContent.value
  };
  
  emit('reply', replyData);
  replyContent.value = '';
};

const toggleReplies = () => {
  showReplies.value = !showReplies.value;
};

// 处理子回复
const onReply = (replyData) => {
  emit('reply', replyData);
};
</script>

<style scoped>
.comment-item {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-main {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-main:hover {
  background: #f0f2f5;
}

.reply-item {
  background: #fff;
  border-left: 3px solid #409eff;
  padding: 15px;
  border-radius: 6px;
  margin-left: 60px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8e8e8;
}

.comment-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-avatar i {
  font-size: 18px;
  color: #999;
}

.comment-meta {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.comment-author {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-badge {
  font-size: 11px;
  color: #fff;
  background: #409eff;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-location {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

.like-btn.is-liked {
  color: #409eff;
}

.comment-content {
  margin-left: 48px;
}

.reply-info {
  font-size: 12px;
  color: #409eff;
  margin-bottom: 4px;
  font-weight: 500;
}

.comment-text {
  font-size: 14px;
  color: #444;
  line-height: 1.6;
  word-wrap: break-word;
}

/* 回复表单 */
.reply-form {
  margin-left: 48px;
  margin-top: 15px;
  padding: 15px;
  background: white;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.reply-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reply-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  resize: vertical;
  font-size: 13px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.reply-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.reply-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 6px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: #e8e8e8;
}

.comment-footer {
  margin-top: 15px;
  margin-left: 48px;
}

.expand-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: all 0.3s ease;
}

.expand-btn:hover {
  color: #409eff;
}

.reply-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
</style>
