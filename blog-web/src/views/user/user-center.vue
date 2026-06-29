<template>
  <div class="user-center-container">
    <h2 class="page-title">个人中心</h2>
    <div class="user-center-content">
      <!-- 用户信息 -->
      <div class="user-info-section">
        <div class="user-avatar-large">
          <img v-img-lazy="'https://picsum.photos/id/1005/200/200'" alt="用户头像" class="avatar-large">
        </div>
        <div class="user-profile">
          <h3 class="username-large">博主名称</h3>
          <p class="user-bio">热爱技术，分享生活</p>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-number">123</span>
              <span class="stat-label">文章</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">45</span>
              <span class="stat-label">说说</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">678</span>
              <span class="stat-label">关注</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">910</span>
              <span class="stat-label">粉丝</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 个人资料 -->
      <div class="profile-section">
        <h3 class="section-title">个人资料</h3>
        <div class="profile-info">
          <div class="info-item">
            <label class="info-label">昵称：</label>
            <span class="info-value">博主名称</span>
          </div>
          <div class="info-item">
            <label class="info-label">邮箱：</label>
            <span class="info-value">example@example.com</span>
          </div>
          <div class="info-item">
            <label class="info-label">注册时间：</label>
            <span class="info-value">2022-01-01</span>
          </div>
          <div class="info-item">
            <label class="info-label">个人简介：</label>
            <span class="info-value">这是一个热爱技术、喜欢分享的博主</span>
          </div>
        </div>
      </div>

      <!-- 最新文章 -->
      <div class="recent-articles-section">
        <h3 class="section-title">最新文章</h3>
        <div class="articles-list">
          <div class="article-item" v-for="article in recentArticles" :key="article.id">
            <div class="article-cover">
              <img v-img-lazy="article.cover" :alt="article.title">
            </div>
            <div class="article-info">
              <h4 class="article-title">{{ article.title }}</h4>
              <p class="article-desc">{{ article.description }}</p>
              <div class="article-meta">
                <span class="article-date">{{ article.date }}</span>
                <span class="article-views">{{ article.views }} 阅读</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserCenter',
  data() {
    return {
      recentArticles: [
        {
          id: 1,
          title: 'Vue3 新特性详解',
          description: '深入探讨 Vue3 的 Composition API 和其他新特性...',
          cover: 'https://picsum.photos/id/1018/200/150',
          date: '2024-01-10',
          views: 1234
        },
        {
          id: 2,
          title: 'Spring Boot 最佳实践',
          description: '总结 Spring Boot 开发中的最佳实践和常见问题解决方案...',
          cover: 'https://picsum.photos/id/1015/200/150',
          date: '2024-01-08',
          views: 987
        },
      ]
    }
  }
}
</script>

<style scoped>
.user-center-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.user-info-section {
  background: white;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  gap: 30px;
  align-items: center;
}

.user-avatar-large {
  flex-shrink: 0;
}

.avatar-large {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
}

.user-profile {
  flex: 1;
}

.username-large {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #333;
}

.user-bio {
  margin: 0 0 20px 0;
  color: #666;
  font-size: 14px;
}

.user-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.profile-section,
.recent-articles-section {
  background: white;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-title {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #333;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-item {
  display: flex;
  gap: 10px;
}

.info-label {
  font-weight: 500;
  color: #666;
  min-width: 80px;
}

.info-value {
  color: #333;
  flex: 1;
}

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.article-item {
  display: flex;
  gap: 20px;
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 6px;
  transition: all 0.3s;
}

.article-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.article-cover {
  flex-shrink: 0;
}

.article-cover img {
  width: 200px;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
}

.article-info {
  flex: 1;
}

.article-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #333;
}

.article-desc {
  margin: 0 0 15px 0;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.article-meta {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #999;
}
</style>
