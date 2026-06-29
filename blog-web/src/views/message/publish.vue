<template>
  <div class="publish-message-container">
    <h2 class="page-title">编辑/新增留言</h2>
    <div class="publish-message-content">
      <form class="publish-form">
        <div class="form-group">
          <label class="form-label">标题</label>
          <input type="text" class="form-input" placeholder="请输入留言标题" v-model="message.title" required>
        </div>
        
        <div class="form-group">
          <label class="form-label">内容</label>
          <textarea class="form-textarea" placeholder="请输入留言内容..." rows="10" v-model="message.content" required></textarea>
        </div>
        
        <div class="form-group">
          <label class="form-label">验证码</label>
          <div class="captcha-group">
            <input type="text" class="form-input" placeholder="请输入验证码" v-model="message.captcha" required>
            <img src="https://picsum.photos/id/100/120/40" alt="验证码" class="captcha">
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="cancel-btn" @click="goBack">取消</button>
          <button type="submit" class="submit-btn">保存留言</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
// 编辑/新增留言页面逻辑
import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';

const router = useRouter();
const route = useRoute();

const message = ref({
  title: '',
  content: '',
  captcha: ''
});

// 如果是编辑模式，加载留言数据
if (route.params.id) {
  // 这里可以通过API获取留言详情数据
  message.value = {
    title: '测试留言标题',
    content: '这是一条测试留言的内容...',
    captcha: ''
  };
}

const goBack = () => {
  router.go(-1);
};

const handleSubmit = (e) => {
  e.preventDefault();
  // 这里可以提交留言数据
  console.log('提交留言:', message.value);
  // 提交成功后返回留言列表
  router.push('/message/list');
};
</script>

<style scoped>
.publish-message-container {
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

.publish-message-content {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.publish-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 0.95rem;
  color: #333;
  font-weight: 500;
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
  min-height: 200px;
}

.captcha-group {
  display: flex;
  gap: 15px;
  align-items: center;
}

.captcha-group .form-input {
  flex: 1;
}

.captcha {
  width: 120px;
  height: 40px;
  object-fit: cover;
  cursor: pointer;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 10px;
}

.cancel-btn, .submit-btn {
  padding: 10px 25px;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.cancel-btn {
  background-color: white;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.cancel-btn:hover {
  color: #409eff;
  border-color: #c6e2ff;
}

.submit-btn {
  background-color: #409eff;
  color: white;
  border: none;
}

.submit-btn:hover {
  background-color: #66b1ff;
}
</style>