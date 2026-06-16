# Litao 个人博客

基于 Vue 3 + Spring Boot 的前后端分离个人博客系统，包含前台展示与后台管理两大模块。

> 🔗 Git 地址：https://gitee.com/mylitaoaa/litao-blog

---

## 项目架构

```
个人博客网/
├── blog-web/        # 博客前台（Vue 3 + Vite + Element Plus + TailwindCSS）
├── admin-vue/       # 后台管理系统（Vue 3 + Vite + Element Plus + ECharts）
└── server-blog/     # 后端服务（Spring Boot 多模块）
    ├── server-admin/  # 业务主模块
    └── server-pojo/   # 实体类/公共模块
```

---

## 技术栈

### 前端

| 分类 | 技术 | 说明 |
|------|------|------|
| 核心框架 | **Vue 3.3** + **Vite 4/5** | Composition API + `<script setup>` |
| 状态管理 | **Pinia** + persistedstate | 模块化 Store + 本地持久化 |
| 路由 | **Vue Router 4** | Hash（前台）/ History（后台） |
| UI 组件库 | **Element Plus 2.x** | 按需自动导入（unplugin-vue-components） |
| CSS 方案 | **Sass** + **TailwindCSS 3** | 预处理器 + 原子化 CSS |
| HTTP 请求 | **Axios** | 双 Token 拦截器 + 统一错误处理 |
| 构建优化 | Vite manualChunks + esbuild + CSS 提取 | 分包策略 + 移除 console |
| 性能优化 | @vueuse/core（Intersection Observer） | 图片懒加载自定义指令 |
| Markdown | md-editor-v3 | 预览 + 代码高亮 |
| 图表 | ECharts 6.x | 后台仪表盘数据可视化 |
| 国际化 | vue-i18n 9.x | 中/英双语切换 |
| 其他 | dayjs / nprogress / lodash / iconify | 日期/进度条/工具函数/图标 |

### 后端

| 分类 | 技术 | 说明 |
|------|------|------|
| 核心框架 | **Spring Boot 3.2.5** + **Java 17** | Jakarta EE 9+ |
| ORM | **MyBatis-Plus 3.5.5** | 雪花算法 ID + 代码生成器 |
| 数据库 | **MySQL 8.0** | 关系型数据存储 |
| 缓存 | **Redis**（Lettuce 连接池） + **Redisson 3.23** | 分布式锁 + 文章缓存 |
| 认证鉴权 | **Sa-Token 1.44** + **RBAC** | 双 Token + 注解鉴权 + 角色权限 |
| 消息队列 | **RabbitMQ**（AMQP） | 文章访问量异步统计 |
| 对象存储 | **MinIO 8.5** | 图片/文件上传存储 |
| 限流 | **自定义 @RateLimiter 注解 + AOP + Redis** | IP + 方法维度限流 |
| 防重 | **自定义 @Idempotent 注解 + Redisson RLock** | 分布式锁防重复提交 |
| 实时推送 | **SSE（Server-Sent Events）** | 站内消息推送 |
| 图形验证码 | **Kaptcha** | 登录验证码 |
| 工具库 | **Hutool 5.8** / **Lombok** / **Fastjson** | 开发效率 |

---

## 核心功能特性

### 前台（blog-web）

- 📄 文章列表与详情展示（Markdown 渲染 + 代码高亮）
- 📅 文章时间轴归档
- 🏷️ 分类/标签筛选文章
- 💬 文章评论区（游客/用户/作者三种身份 + 表情 + 递归回复树）
- 👍 文章/评论点赞
- 📷 相册/图库浏览
- 💡 说说（类似朋友圈/微博）
- 🔗 友情链接 / 资源导航
- 📨 站内留言板

### 后台（admin-vue）

- ✍️ 文章管理（新增/编辑/删除，WangEditor 富文本编辑器）
- 🏷️ 分类与标签管理
- 💬 评论审核与管理
- 📊 仪表盘数据可视化（ECharts 图表）
- 🖼️ 相册与照片上传管理（MinIO 存储 + Cropper 裁剪）
- 👤 用户管理与权限控制（双 Token 认证）
- 🌐 网站配置管理
- 📡 说说管理（发布/查询）
- 🔄 路由权限管理
- 🌤️ 天气组件（高德地图 API）

### 后端关键设计

| 特性 | 实现方案 |
|------|----------|
| **双 Token 无感刷新** | Access Token（30min）+ Refresh Token（7d），Axios 拦截器自动续期 + 请求队列防并发刷新 |
| **文章缓存策略** | Redis 缓存 + Redisson 分布式锁防击穿 + 随机过期防雪崩 + 空值缓存防穿透 |
| **接口限流** | 自定义 `@RateLimiter` 注解，AOP 切面 + Redis 计数器，支持自定义频率与时间窗口 |
| **UV/PV 统计** | Redis HyperLogLog 去重 UV + INCR 计数 PV + RabbitMQ 异步同步到 MySQL |
| **SSE 实时推送** | 游客/用户双向通信，群发/私聊模式，离线消息补发，异步线程池推送 |
| **雪花 ID** | MyBatis-Plus `ASSIGN_ID` 策略，分布式唯一主键 |

---

## 快速启动

### 环境要求

| 依赖 | 版本 |
|------|------|
| Node.js | 16+ |
| JDK | 1.8 |
| Maven | 3.x |
| MySQL | 8.0 |
| Redis | 5+ |
| RabbitMQ | 3.x |
| MinIO | 最新版 |

### 1. 数据库

```bash
# 导入 SQL 文件
mysql -u root -p litao_blog < litao_blog.sql
```

> 新增表（需手动执行）：
> - `blog_message` — 留言板
> - `blog_link` — 友链
> - `blog_chat_message` — 聊天消息

### 2. 后端

```bash
cd server-blog
# 修改 application.yml 中的 MySQL/Redis/RabbitMQ/MinIO 连接信息
mvn clean install
mvn spring-boot:run -pl server-admin
```

### 3. 前台

```bash
cd blog-web
npm install
npm run dev        # 默认 http://localhost:91
```

### 4. 后台管理

```bash
cd admin-vue
npm install
npm run dev        # 默认 http://localhost:5173
```

---

## 前端构建优化

```javascript
// vite.config.js — blog-web/manualChunks 策略
{
  'vue-vendor':   ['vue', 'vue-router', 'pinia'],       // 核心框架（稳定，长期缓存）
  'element-plus': ['element-plus/...'],                   // UI 组件
  'utils':        ['dayjs', 'md-editor-v3'],              // 工具库
  'icons':        ['@element-plus/icons-vue'],            // 图标
}
// + Element Plus 按需自动引入 + esbuild 生产剔除 console/debugger
// + CSS 独立提取 + SVGO multipass 压缩
```

---

## 项目目录结构速览

```
blog-web/src/
├── api/            # API 接口层
├── assets/style/   # 全局样式（base/dark/element/tailwind）
├── components/     # 公共组件
│   ├── Layout/     # 布局组件
│   ├── Skeleton/   # 骨架屏组件
│   └── comment/    # 评论组件（CommentInput）
├── composables/    # 可复用逻辑 Hooks（useArticle / useComment）
├── directives/     # 自定义指令（v-img-lazy / v-bg-lazy）
├── router/         # 路由配置
├── stores/         # Pinia Store（user / editorTheme）
├── utils/          # 工具函数
└── views/          # 页面视图

admin-vue/src/
├── api/            # API 接口层
├── assets/         # 静态资源
├── components/     # 公共组件
├── directive/      # 自定义指令
├── layout/         # 布局组件
├── router/         # 路由配置
├── store/          # Pinia Store
└── views/          # 页面视图

server-blog/
├── server-admin/   # 业务模块
│   └── src/main/java/com/litao/
│       ├── annotation/     # 自定义注解（@RateLimiter / @Idempotent）
│       ├── aspect/         # AOP 切面（限流 / 防重）
│       ├── config/         # 配置类（CORS / Redis / MinIO / SSE / RabbitMQ）
│       ├── controller/     # 控制器（web / admin）
│       ├── interceptor/    # 拦截器（JWT 认证）
│       ├── service/        # 业务服务层
│       ├── task/           # 定时任务
│       └── utils/          # 工具类（IP / Redis / Snowflake）
└── server-pojo/    # 实体/公共模块
    └── src/main/java/com/litao/
        ├── entity/         # 数据库实体
        ├── vo/             # 视图对象
        └── constant/       # 常量定义
```

---

## 许可证

MIT License © 2024 Litao
