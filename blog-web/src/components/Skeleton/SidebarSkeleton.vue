<template>
  <el-card class="sidebar-skeleton">
    <el-skeleton animated>
      <template #template>
        <!-- 头像背景区域 -->
        <el-skeleton-item variant="image" class="avatar-background" />
        
        <!-- 头像和名称 -->
        <div class="avatar-section">
          <el-skeleton-item variant="circle" class="avatar" />
          <el-skeleton-item variant="text" class="name" />
        </div>
        
        <!-- 个人简介 -->
        <el-skeleton-item variant="text" class="bio" />
        
        <!-- 统计信息 -->
        <div class="stats-section">
          <div v-for="i in 3" :key="i" class="stat-item">
            <el-skeleton-item variant="text" class="stat-label" />
            <el-skeleton-item variant="text" class="stat-value" />
          </div>
        </div>
        
        <!-- Gitee 按钮 -->
        <el-skeleton-item variant="button" class="gitee-btn" />
        
        <!-- 社交链接 -->
        <div class="social-links">
          <el-skeleton-item 
            v-for="i in 4" 
            :key="i" 
            variant="circle" 
            class="social-icon" 
          />
        </div>
      </template>
    </el-skeleton>
  </el-card>
</template>

<script setup>
// 骨架屏组件，用于右侧边栏加载状态
</script>

<style lang="scss" scoped>
.sidebar-skeleton {
  :deep(.el-skeleton) {
    width: 100%;
  }
  
  .avatar-background {
    height: 160px;
    width: 100%;
    border-radius: 4px;
    margin-bottom: 16px;
  }
  
  .avatar-section {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
    padding: 0 16px;
    
    .avatar {
      width: 50px;
      height: 50px;
      margin-right: 12px;
    }
    
    .name {
      width: 100px;
      height: 20px;
    }
  }
  
  .bio {
    width: 80%;
    height: 16px;
    margin: 0 auto 24px;
  }
  
  .stats-section {
    display: flex;
    justify-content: space-around;
    margin-bottom: 24px;
    padding: 0 16px;
    
    .stat-item {
      text-align: center;
      
      .stat-label {
        width: 40px;
        height: 14px;
        margin-bottom: 8px;
      }
      
      .stat-value {
        width: 30px;
        height: 18px;
      }
    }
  }
  
  .gitee-btn {
    width: 100%;
    height: 40px;
    margin-bottom: 24px;
  }
  
  .social-links {
    display: flex;
    justify-content: center;
    gap: 16px;
    
    .social-icon {
      width: 32px;
      height: 32px;
    }
  }
}
</style>
