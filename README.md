<<<<<<< HEAD
# litao_blog
李韬的个人博客
=======
# Litao 个人博客

基于 Vue 3 + Spring Boot 的前后端分离个人博客系统，包含前台展示与后台管理两大模块。

> Git 地址：https://gitee.com/mylitaoaa/litao-blog

---

## 项目架构

```
个人博客网/
├── blog-web/        # 博客前台（Vue 3 + Vite + Element Plus + TailwindCSS）
├── admin-vue/       # 后台管理系统（Vue 3 + Vite + Element Plus + ECharts）
├── uni-vue3-web/    # App端（UniApp + Vue 3 + Pinia，支持多端发布）
└── server-blog/     # 后端服务（Spring Boot 多模块）
    ├── server-common/    # 公共模块（工具类/注解/常量）
    ├── server-pojo/      # 实体类/DTO/VO
    ├── server-mapper/    # 数据访问层（MyBatis-Plus Mapper）
    ├── server-service/   # 业务逻辑层
    └── server-admin/     # Web 层（Controller/Config/WebSocket）
```

---

## 技术栈

### 前端

| 分类 | 技术 | 说明 |
|------|------|------|
| 核心框架 | **Vue 3** + **Vite** | Composition API + `<script setup>` |
| 状态管理 | **Pinia** + persistedstate | 模块化 Store + 本地持久化 |
| 路由 | **Vue Router 4** | Hash（前台）/ History（后台） |
| UI 组件库 | **Element Plus 2.x** | 按需自动导入（unplugin-auto-import + unplugin-vue-components） |
| CSS 方案 | **Sass** + **TailwindCSS** | 预处理器 + 原子化 CSS |
| HTTP 请求 | **Axios** | 请求拦截器自动带 Token + 统一错误处理 |
| 构建优化 | Vite manualChunks + esbuild | 分包策略 + 移除 console |
| Markdown | md-editor-v3 | 预览 + 代码高亮 |
| 图表 | ECharts | 后台仪表盘数据可视化 |
| 国际化 | vue-i18n | 中/英双语切换 |
| 其他 | dayjs / nprogress / @vueuse/core | 日期/进度条/工具函数 |

### 后端

| 分类 | 技术 | 说明 |
|------|------|------|
| 核心框架 | **Spring Boot 3.2** + **Java 17** | Jakarta EE 9+ |
| ORM | **MyBatis-Plus 3.5.7** | 雪花算法 ID |
| 数据库 | **MySQL 8.0** | 关系型数据存储 |
| 缓存 | **Redis**（Lettuce 连接池） + **Redisson** | 分布式锁 + 文章缓存 |
| 认证鉴权 | **Sa-Token 1.44** + **RBAC** | 单 Token 滑动过期（30min + 7d 活跃续期）+ 注解鉴权 |
| 消息队列 | **RabbitMQ** | 文章访问量异步统计 |
| 对象存储 | **MinIO** | 图片/文件上传存储 |
| 接口限流 | **自定义 @RateLimiter + AOP + Redis** | IP 维度限流 |
| 防重复提交 | **自定义 @Idempotent + Redisson RLock** | 分布式锁防重复 |
| 实时推送 | **SSE + WebSocket** | 站内消息 / 实时聊天 |
| 图形验证码 | **Kaptcha** | 登录验证码 |
| 工具库 | **Hutool / Lombok / Fastjson** | 开发效率 |

---

## 核心功能特性

### 前台（blog-web）

- 文章列表与详情展示（Markdown 渲染 + 代码高亮）
- 文章时间轴归档
- 分类/标签筛选文章
- 文章评论区（登录后评论 + 递归回复树）
- 文章/说说点赞
- 相册/图库浏览
- 说说（发布/点赞/评论）
- 友情链接（展示 + 申请）
- 资源导航（前端/后端推荐）
- 站内留言板
- 实时聊天室（公聊 + 单聊 + SVG 表情 + 图片发送 + 离线消息 + 在线用户列表）
- 站内消息推送（SSE 通知）

### 后台（admin-vue）

- 文章管理（新增/编辑/删除，WangEditor 富文本编辑器）
- 分类与标签管理
- 评论审核与管理
- 留言管理（增删改查 + 字号切换）
- 友链管理（CRUD + 审核 + 用户申请处理）
- 仪表盘数据可视化（统计卡片 + 快捷入口 + 更新日志）
- 相册与照片上传管理（MinIO 存储）
- 用户管理与权限控制（RBAC）
- 网站配置管理
- 说说管理
- 路由权限管理

### 后端关键设计

| 特性 | 实现方案 |
|------|----------|
| **Token 认证** | SaToken 单 Token，30min 超时 + 7d 活跃滑动续期，Axios 拦截器自动携带 |
| **文章缓存策略** | Redis 缓存 + Redisson 分布式锁防击穿 + 随机过期防雪崩 |
| **接口限流** | 自定义 `@RateLimiter` 注解，AOP 切面 + Redis 计数器 |
| **防重复提交** | 自定义 `@Idempotent` 注解 + Redisson 分布式锁 |
| **SSE 消息推送** | 全局广播 + 离线消息补发 + 文章级已读标记 |
| **WebSocket 聊天** | 公聊广播 + 单聊点对点 + SaToken 握手鉴权 + MySQL 持久化 |
| **雪花 ID** | MyBatis-Plus `ASSIGN_ID` 策略 |

---

## 快速启动

### 环境要求

| 依赖 | 版本 |
|------|------|
| Node.js | 16+ |
| JDK | 17 |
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

> 新增表（SQL 文件中已包含）：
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
npm run dev
```

### 4. 后台管理

```bash
cd admin-vue
npm install
npm run dev
```

---

## 前端构建优化

```javascript
// vite.config.js — blog-web manualChunks 策略
{
  'vue-vendor':   ['vue', 'vue-router', 'pinia'],
  'element-plus': ['element-plus/...'],
  'utils':        ['dayjs', 'md-editor-v3'],
  'icons':        ['@element-plus/icons-vue'],
}
// + Element Plus 按需自动引入 + esbuild 生产剔除 console/debugger
// + CSS 独立提取 + SVGO multipass 压缩
```

---

## 项目目录结构

```
blog-web/src/
├── api/            # API 接口层
├── assets/         # 静态资源（style/svg）
├── components/     # 公共组件
│   ├── Layout/     # 布局组件（Header/Footer）
│   ├── ChatWidget/ # 聊天室组件
│   └── comment/    # 评论组件
├── composables/    # 可复用 Hooks（useArticle/useComment）
├── directives/     # 自定义指令
├── router/         # 路由配置
├── stores/         # Pinia Store（user/blog）
├── utils/          # 工具函数
└── views/          # 页面视图

admin-vue/src/
├── api/            # API 接口层
├── assets/         # 静态资源
├── components/     # 公共组件
├── router/         # 路由配置
├── store/          # Pinia Store
├── utils/          # 工具函数
└── views/          # 页面视图

uni-vue3-web/src/
├── api/            # API 接口层
├── components/     # 公共组件（ArticleCard/BlogTabBar/PageHeader）
├── config/         # 全局配置
├── pages/          # 页面视图（首页/文章/分类/标签/相册/说说/消息/我的）
├── static/         # 静态资源（TabBar 图标）
├── stores/         # Pinia Store（blog/user）
├── utils/          # 工具函数（request/format/markdown）
├── App.vue         # 根组件
├── main.js         # 入口文件
└── pages.json      # 页面路由配置

server-blog/
├── server-common/      # 公共模块
│   └── src/main/java/com/litao/
│       ├── annotation/     # @RateLimiter/@Idempotent
│       ├── aspect/         # AOP 切面
│       └── utils/          # IP/Redis/Password 工具类
├── server-pojo/        # 实体模块
│   └── src/main/java/com/litao/
│       ├── entity/         # 数据库实体（User/Article/Comment 等）
│       ├── dto/            # 数据传输对象
│       ├── vo/             # 视图对象
│       └── constant/       # Redis/RabbitMQ 常量
├── server-mapper/      # 数据访问层
├── server-service/     # 业务逻辑层
└── server-admin/       # Web 层
    └── src/main/java/com/litao/
        ├── config/         # 配置类（CORS/Redis/MinIO/SaToken/WebSocket）
        ├── controller/     # REST 控制器
        │   └── web/        # 前台公开接口
        ├── websocket/      # WebSocket Handler
        └── listener/       # RabbitMQ 监听器
```

---

## 许可证

MIT License © 2024 Litao
>>>>>>> master
