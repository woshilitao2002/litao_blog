<template>
  <div class="message-component" :class="type">
    <el-badge :value="unreadCount" :max="99" class="message-badge">
      <el-button 
        circle 
        size="small"
        class="message-btn"
        @click="showMessageDialog"
      >
        <i class="iconfont icon-xiaoxi"></i>
      </el-button>
    </el-badge>

    <el-dialog
      v-model="dialogVisible"
      :title="'消息中心'"
      width="400px"
      :append-to-body="true"
    >
      <div class="message-list">
        <div v-if="messages.length === 0" class="no-messages">
          <i class="iconfont icon-pinglun"></i>
          <p>暂无消息</p>
        </div>
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{ unread: !msg.read }"
          @click="markAsRead(msg)"
        >
          <div class="message-header">
            <span class="message-title">{{ msg.title }}</span>
            <span class="message-time">{{ msg.time }}</span>
          </div>
          <div class="message-content">{{ msg.content }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';

const props = defineProps({
  type: {
    type: String,
    default: 'pc' // pc or mobile
  }
});

const dialogVisible = ref(false);
const messages = ref([
  // 示例数据
  {
    id: 1,
    title: '系统通知',
    content: '欢迎使用博客系统！',
    time: '2024-01-15 14:30',
    read: false
  }
]);

const unreadCount = computed(() => {
  return messages.value.filter(msg => !msg.read).length;
});

const showMessageDialog = () => {
  dialogVisible.value = true;
};

const markAsRead = (msg) => {
  if (!msg.read) {
    msg.read = true;
    ElMessage.success('消息已读');
  }
};

// 暴露添加消息的方法
defineExpose({
  addMessage: (message) => {
    messages.value.unshift({
      id: Date.now(),
      ...message,
      read: false
    });
  },
  clearMessages: () => {
    messages.value = [];
  }
});
</script>

<style scoped>
.message-component {
  display: inline-block;
}

.message-badge {
  cursor: pointer;
}

.message-btn {
  padding: 8px;
  font-size: 16px;
}

.message-btn:hover {
  background: rgba(64, 158, 255, 0.1);
}

.message-list {
  max-height: 400px;
  overflow-y: auto;
}

.no-messages {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.no-messages i {
  font-size: 48px;
  color: #e8e8e8;
  margin-bottom: 10px;
}

.message-item {
  padding: 15px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: background 0.3s;
}

.message-item:hover {
  background: #f5f7fa;
}

.message-item.unread {
  background: #e3f2fd;
  border-left: 3px solid #409eff;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-title {
  font-weight: 500;
  color: #333;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-content {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

.message-item:last-child {
  border-bottom: none;
}
</style>
