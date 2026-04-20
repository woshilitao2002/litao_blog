<template>
  <div class="message-container">
    <h2 class="page-title">留言板</h2>
    <div class="message-content">
      <!-- 留言表单 -->
      <div class="message-form-section">
        <h3 class="form-title">发表留言</h3>
        <form class="message-form" @submit.prevent="submitMessage">
          <div class="form-group">
            <input
              type="text"
              class="form-input"
              placeholder="您的名字"
              v-model="messageForm.username"
              required
            >
          </div>
          <div class="form-group">
            <input
              type="email"
              class="form-input"
              placeholder="您的邮箱"
              v-model="messageForm.email"
              required
            >
          </div>
          <div class="form-group">
            <textarea
              class="form-textarea"
              placeholder="请输入留言内容..."
              rows="5"
              v-model="messageForm.content"
              required
            ></textarea>
          </div>
          <div class="form-group captcha-group">
            <input
              type="text"
              class="form-input captcha-input"
              placeholder="验证码"
              v-model="messageForm.captcha"
              required
            >
            <img
              :src="captchaUrl"
              alt="验证码"
              class="captcha"
              @click="refreshCaptcha"
            >
          </div>
          <button
            type="submit"
            class="submit-btn"
            :disabled="submitting"
          >
            {{ submitting ? '提交中...' : '提交留言' }}
          </button>
        </form>
      </div>

      <!-- 留言列表 -->
      <div class="message-list-section">
        <h3 class="list-title">留言列表</h3>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading">
          正在加载留言...
        </div>

        <div v-else>
          <div class="message-list" v-if="messages.length > 0">
            <div class="message-item" v-for="message in messages" :key="message.id">
              <div class="message-header">
                <div class="message-user">
                  <img
                    :src="message.userAvatar || 'https://picsum.photos/id/1005/50/50'"
                    :alt="message.username"
                    class="user-avatar"
                  >
                  <div>
                    <h4 class="username">{{ message.username }}</h4>
                    <p class="message-time">{{ formatDate(message.createTime) }}</p>
                  </div>
                </div>
              </div>
              <div class="message-body">
                <p class="message-text">{{ message.messageContent }}</p>
              </div>
              <div class="message-footer">
                <button class="reply-btn" @click="replyToMessage(message)">
                  回复
                </button>
                <span class="like-count">
                  👍 {{ message.likeCount || 0 }}
                </span>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else class="empty">
            暂无留言，快来抢沙发吧！
          </div>

          <!-- 分页 -->
          <div v-if="total > 0" class="pagination">
            <button
              class="page-btn"
              :disabled="currentPage === 1"
              @click="changePage(currentPage - 1)"
            >
              上一页
            </button>
            <button
              v-for="page in totalPages"
              :key="page"
              class="page-btn"
              :class="{ active: currentPage === page }"
              @click="changePage(page)"
            >
              {{ page }}
            </button>
            <button
              class="page-btn"
              :disabled="currentPage === totalPages"
              @click="changePage(currentPage + 1)"
            >
              下一页
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// 留言列表页面逻辑
import { ref, onMounted } from 'vue';
import messageApi from '../../utils/messageApi';

// 留言表单数据
const messageForm = ref({
  username: '',
  email: '',
  content: '',
  captcha: ''
});

// 验证码相关
const captchaUrl = ref('');

// 加载状态
const loading = ref(false);
const submitting = ref(false);

// 分页相关
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const totalPages = ref(0);

// 留言列表数据
const messages = ref([]);

// 格式化日期
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return d.toLocaleString();
};

// 计算总页数
const calculateTotalPages = () => {
  totalPages.value = Math.ceil(total.value / pageSize.value);
};

// 获取验证码
const refreshCaptcha = async () => {
  try {
    const response = await messageApi.getCaptcha();
    // 将二进制数据转换为URL
    captchaUrl.value = URL.createObjectURL(new Blob([response.data]));
  } catch (error) {
    console.error('获取验证码失败:', error);
  }
};

// 获取留言列表
const fetchMessages = async () => {
  loading.value = true;
  try {
    const response = await messageApi.getMessages({
      pageNum: currentPage.value,
      pageSize: pageSize.value
    });
    messages.value = response.records || [];
    total.value = response.total || 0;
    calculateTotalPages();
  } catch (error) {
    console.error('获取留言列表失败:', error);
  } finally {
    loading.value = false;
  }
};

// 提交留言
const submitMessage = async () => {
  submitting.value = true;
  try {
    await messageApi.addMessage(messageForm.value);
    // 提交成功后重置表单
    messageForm.value = {
      username: '',
      email: '',
      content: '',
      captcha: ''
    };
    // 刷新验证码
    refreshCaptcha();
    // 重新获取留言列表
    fetchMessages();
    // 可以添加成功提示
  } catch (error) {
    console.error('提交留言失败:', error);
    // 可以添加错误提示
  } finally {
    submitting.value = false;
  }
};

// 回复留言
const replyToMessage = (message) => {
  // 可以实现回复功能，这里暂时不实现
  console.log('回复留言:', message);
};

// 切换分页
const changePage = (page) => {
  currentPage.value = page;
  fetchMessages();
};

// 组件挂载时初始化数据
onMounted(() => {
  refreshCaptcha();
  fetchMessages();
});
</script>

<style scoped>
.message-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.message-content {
  display: flex;
  gap: 30px;
  flex-direction: column;
}

.message-form-section, .message-list-section {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.form-title, .list-title {
  font-size: 1.3rem;
  color: #333;
  margin: 0 0 20px;
}

.message-form {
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
  min-height: 120px;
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
}

.submit-btn:hover {
  background-color: #66b1ff;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.message-item {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 6px 0 rgba(0, 0, 0, 0.05);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.message-user {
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

.message-time {
  font-size: 0.85rem;
  color: #666;
  margin: 2px 0 0;
}

.message-body {
  margin-bottom: 15px;
}

.message-text {
  color: #444;
  line-height: 1.6;
}

.message-footer {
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

.pagination {
  display: flex;
  justify-content: center;
  gap: 10px;
}

.page-btn {
  padding: 8px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: white;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s ease;
}

.page-btn:hover:not(.active) {
  color: #409eff;
  border-color: #c6e2ff;
}

.page-btn.active {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}
</style>