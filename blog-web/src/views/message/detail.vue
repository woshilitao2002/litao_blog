<template>
  <div class="message-detail-container">
    <h2 class="page-title">留言详情</h2>
    <div class="message-detail-content">
      <!-- 留言详情 -->
      <div class="message-detail">
        <div class="message-header">
          <h3 class="message-title">{{ message.title }}</h3>
          <div class="message-meta">
            <span class="meta-item">{{ message.author }}</span>
            <span class="meta-item">{{ message.time }}</span>
            <span class="meta-item">{{ message.views }} 浏览</span>
          </div>
        </div>
        
        <div class="message-body">
          <p class="message-content">{{ message.content }}</p>
        </div>
        
        <div class="message-footer">
          <div class="message-actions">
            <button class="action-btn">
              <span class="icon">👍</span>
              <span class="count">{{ message.likes }}</span>
            </button>
            <button class="action-btn">
              <svg class="icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              <span class="count">{{ message.comments }}</span>
            </button>
            <button class="action-btn">
              <span class="icon">🔄</span>
              <span class="count">{{ message.shares }}</span>
            </button>
          </div>
        </div>
      </div>
      
      <!-- 评论区 -->
      <div class="comments-section">
        <h3 class="comments-title">评论 ({{ comments.length }})</h3>
        
        <!-- 评论列表 -->
        <div class="comments-list">
          <div class="comment-item" v-for="comment in comments" :key="comment.id">
            <div class="comment-header">
              <div class="comment-user">
                <img :src="comment.avatar" :alt="comment.username" class="user-avatar">
                <div>
                  <h4 class="username">{{ comment.username }}</h4>
                  <p class="comment-time">{{ comment.time }}</p>
                </div>
              </div>
            </div>
            <div class="comment-body">
              <p class="comment-content">{{ comment.content }}</p>
            </div>
            <div class="comment-footer">
              <button class="reply-btn">回复</button>
              <span class="like-count">👍 {{ comment.likes }}</span>
            </div>
          </div>
        </div>
        
        <!-- 评论表单 -->
        <div class="comment-form-section">
          <h4 class="add-comment-title">发表评论</h4>
          <form class="comment-form">
            <div class="form-group">
              <input type="text" class="form-input" placeholder="您的名字" required>
            </div>
            <div class="form-group">
              <input type="email" class="form-input" placeholder="您的邮箱" required>
            </div>
            <div class="form-group">
              <textarea class="form-textarea" placeholder="请输入评论内容..." rows="4" required></textarea>
            </div>
            <div class="form-group">
              <input type="text" class="form-input" placeholder="验证码" required>
              <img src="https://picsum.photos/id/100/120/40" alt="验证码" class="captcha">
            </div>
            <button type="submit" class="submit-btn">提交评论</button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// 留言详情页面逻辑
import { ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

// 留言详情数据
const message = ref({
  id: route.params.id || 1,
  title: '测试留言标题',
  author: '访客123',
  time: '2023-10-15 14:30:00',
  views: 123,
  content: '这是一条测试留言的详细内容。\n\n这里可以包含多行文本，模拟真实的留言内容。留言详情页面会显示留言的完整信息，包括标题、作者、发布时间、浏览量等元数据，以及完整的留言内容。\n\n用户还可以在页面下方发表评论，与留言作者和其他访客进行互动。',
  likes: 45,
  comments: 12,
  shares: 3
});

// 评论数据
const comments = ref([
  {
    id: 1,
    username: '访客456',
    avatar: 'https://picsum.photos/id/102/50/50',
    time: '2023-10-15 15:00:00',
    content: '这是一条测试评论，内容很精彩！',
    likes: 12
  },
  {
    id: 2,
    username: '访客789',
    avatar: 'https://picsum.photos/id/103/50/50',
    time: '2023-10-15 16:30:00',
    content: '感谢分享，学到了很多知识。',
    likes: 8
  }
]);
</script>

<style scoped>
.message-detail-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.message-detail-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.message-detail, .comments-section {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.message-header {
  margin-bottom: 25px;
}

.message-title {
  font-size: 1.6rem;
  color: #333;
  margin: 0 0 15px;
  line-height: 1.4;
}

.message-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  font-size: 0.9rem;
  color: #666;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
}

.message-body {
  margin-bottom: 25px;
}

.message-content {
  color: #444;
  line-height: 1.8;
  white-space: pre-line;
}

.message-footer {
  border-top: 1px solid #eee;
  padding-top: 20px;
}

.message-actions {
  display: flex;
  gap: 25px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  font-size: 0.9rem;
  transition: color 0.2s ease;
  padding: 5px 0;
}

.action-btn:hover {
  color: #409eff;
}

.icon {
  font-size: 1.1rem;
}

.count {
  font-size: 0.9rem;
}

.comments-title {
  font-size: 1.3rem;
  color: #333;
  margin: 0 0 25px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.comment-item {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 6px 0 rgba(0, 0, 0, 0.05);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.comment-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  object-fit: cover;
}

.username {
  font-size: 1rem;
  color: #333;
  margin: 0;
}

.comment-time, .comment-time {
  font-size: 0.85rem;
  color: #666;
  margin: 2px 0 0;
}

.comment-body {
  margin-bottom: 15px;
}

.comment-content {
  color: #444;
  line-height: 1.6;
}

.comment-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

.reply-btn {
  padding: 6px 12px;
  background-color: #ecf5ff;
  color: #409eff;
  border: 1px solid #d9ecff;
  border-radius: 4px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.reply-btn:hover {
  background-color: #d9ecff;
}

.like-count {
  color: #666;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 5px;
}

.comment-form-section {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 25px;
}

.add-comment-title {
  font-size: 1.1rem;
  color: #333;
  margin: 0 0 20px;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-input, .form-textarea {
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 0.95rem;
  transition: border-color 0.2s ease;
}

.form-input:focus, .form-textarea:focus {
  outline: none;
  border-color: #409eff;
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.captcha {
  width: 120px;
  height: 40px;
  object-fit: cover;
  margin-top: 8px;
  cursor: pointer;
}

.submit-btn {
  padding: 12px 20px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.2s ease;
  align-self: flex-end;
}

.submit-btn:hover {
  background-color: #66b1ff;
}
</style>