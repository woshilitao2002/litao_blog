<template>
  <transition name="fade-slide">
    <div 
      v-show="isVisible" 
      class="back-top" 
      @click="scrollToTop"
      title="返回顶部"
    >
      <el-icon class="back-icon"><ArrowUp /></el-icon>
    </div>
  </transition>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { ArrowUp } from '@element-plus/icons-vue';

const isVisible = ref(false);
const scrollThreshold = 300; // 滚动多少像素后显示按钮

// 监听滚动事件
const handleScroll = () => {
  const scrollY = window.scrollY || document.documentElement.scrollTop;
  isVisible.value = scrollY > scrollThreshold;
};

// 平滑滚动到顶部
const scrollToTop = () => {
  const start = window.scrollY || document.documentElement.scrollTop;
  const startTime = performance.now();
  const duration = 800; // 动画持续时间（毫秒）
  
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime;
    const progress = Math.min(elapsed / duration, 1);
    
 
    
  

    
    window.scrollTo(0,0);
    
    if (progress < 1) {
      requestAnimationFrame(animate);
    }
  };
  
  requestAnimationFrame(animate);
};

onMounted(() => {
  handleScroll(); // 初始化检查
  window.addEventListener('scroll', handleScroll, { passive: true });
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>

<style lang="scss" scoped>
.back-top {
  position: fixed;
  bottom: 50px;
  right: 50px;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #8B4513 0%, #A0522D 50%, #CD853F 100%);
  border-radius: 50%;
  cursor: pointer;
  z-index: 1000;
  box-shadow: 0 4px 15px rgba(139, 69, 19, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;

  
  &:hover {
    transform: translateY(-5px) scale(1.05);
    box-shadow: 0 8px 25px rgba(139, 69, 19, 0.6);
    background: linear-gradient(135deg, #A0522D 0%, #8B4513 50%, #D2691E 100%);
  }
  
  &:active {
    transform: translateY(-2px) scale(0.95);
  }
}

.back-icon {
  font-size: 15px;
  color: #FFF8DC;
  animation: float 3s ease-in-out infinite;
  filter: drop-shadow(0 0 2px rgba(92, 64, 51, 0.5));
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-3px);
  }
}

// 淡入淡出+滑动动画
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.8);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(30px) scale(0.8);
}

// 响应式设计
@media (max-width: 768px) {
  .back-top {
    bottom: 80px;
    right: 20px;
    width: 48px;
    height: 48px;
  }
  
  .back-icon {
    font-size: 20px;
  }
}
</style>