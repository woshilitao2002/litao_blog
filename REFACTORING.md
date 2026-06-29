# 重构记录：Spring Boot 2 → 3 + Sa-Token RBAC

## 概览

| 项目 | 重构前 | 重构后 |
|------|--------|--------|
| Spring Boot | 2.7.6 | **3.2.5** |
| Java | 1.8 | **17** |
| 安全框架 | Spring Security Core + JJWT | **Sa-Token 1.44.0** |
| ORM | MyBatis-Plus 3.3.2 | **MyBatis-Plus 3.5.5** |
| 权限模型 | 简单用户/管理员 | **RBAC（角色 + 权限码）** |

---

## 改动文件清单

### 新增文件

| 文件 | 说明 |
|------|------|
| `config/SaTokenConfigure.java` | Sa-Token 路由拦截器 + WebMVC 配置 |
| `config/StpInterfaceImpl.java` | RBAC 权限/角色加载实现 |
| `mapper/UserMapper.java` | 用户表 MyBatis-Plus Mapper |
| `REFACTORING.md` | 本文档 |

### 删除文件

| 文件 | 替代方案 |
|------|---------|
| `utils/JwtUtils.java` | `cn.dev33.satoken.stp.StpUtil` |
| `properties/JwtProperties.java` | `application.yml` → `sa-token.*` |
| `interceptor/LoginAuthInterceptor.java` | `SaTokenConfigure` 统一拦截 |

### 修改文件

| 文件 | 改动内容 |
|------|---------|
| `pom.xml`（3个） | SB3 + MP3.5 + Sa-Token，移除 Security/JWT |
| `application.yml` | 新增 `sa-token.*` 配置，移除 `litao.jwt.*` |
| `PasswordUtil.java` | `Spring Security BCrypt` → `Sa-Token BCrypt` |
| `LoginRegisterController.java` | `JwtUtils.generate*()` → `StpUtil.login()` |
| `UserInfoController.java` | `JwtUtils`/`BaseContext` → `StpUtil` |
| `GlobalExceptionHandler.java` | 新增 Sa-Token 异常处理 |
| `ResourcesConfig.java` | 移除登录拦截器注册 |
| `LoginRegisterServiceImpl.java` | 移除 Spring Security 导入 |
| 9 个 Controller | 添加 `@SaCheckRole("admin")` |
| 全量 `.java` | `javax.*` → `jakarta.*` |

---

## RBAC 权限模型

### 数据库角色（user.role 字段）

| role | 角色 | 说明 |
|------|------|------|
| `'1'` | admin | 超级管理员，拥有全部权限 |
| `'2'` | user | 普通用户，仅前台基础权限 |

### 权限码清单

| 权限码 | 说明 |
|--------|------|
| `article:add` | 新增文章 |
| `article:edit` | 编辑文章 |
| `article:delete` | 删除文章 |
| `article:list` | 查看文章列表 |
| `comment:delete` | 删除评论 |
| `user:manage` | 管理用户 |
| `category:manage` | 管理分类 |
| `tag:manage` | 管理标签 |
| `photo:manage` | 管理相册 |
| `talk:manage` | 管理说说 |
| `system:view` | 查看仪表盘 |

### 注解鉴权示例

```java
// 类级别：仅 admin 可访问
@SaCheckRole("admin")
@RestController
public class ArticleController { ... }

// 方法级别：仅 admin 可删除
@SaCheckPermission("article:delete")
@DeleteMapping("/{id}")
public Result deleteArticle(@PathVariable Long id) { ... }
```

---

## 前端适配指南

### 1. 登录响应字段变化

```javascript
// 旧版
{ code: 200, msg: "登录成功", token: "eyJ...", refreshToken: "eyJ..." }

// 新版 → admin-vue/src/api/Login.js 需适配
{ code: 200, msg: "登录成功",
  token: "uuid-token",           // Sa-Token 格式 Token
  tokenName: "authorization",    // 前端存放 Header 名称
  userId: 1,
  role: "1"                      // 新增：用户角色（'1'=admin）
}
```

### 2. Token 有效期

| 场景 | 有效期 | 刷新机制 |
|------|--------|---------|
| 管理端登录 | 30 分钟 | 每次请求自动续期 |
| 无操作过期 | 7 天 | `active-timeout` 自动清理 |
| 用户端登录 | 30 天 | 单 Token |

### 3. 请求头格式（不变）

```javascript
Authorization: litao-blog-xxx-xxx-xxx
```

### 4. 前台（blog-web）评论功能（无感知）

前台评论等公开接口已在 `SaTokenConfigure` 中配置放行，无需修改。

---

## 验证清单

- [ ] `mvn clean install` 编译通过
- [ ] 管理端登录 → 返回 token + role
- [ ] 登录后访问 `/articles` → 200 正常
- [ ] 普通用户访问管理端接口 → 403 "无权访问，需要角色：admin"
- [ ] 未登录访问 → 401 "请先登录"
- [ ] Token 过期后自动续期
- [ ] 前台评论功能正常（无需认证）
- [ ] Vue 前端登录适配新响应格式

---

# 新增：App端（UniApp + Vue 3）

## 概览

| 项目 | 说明 |
|------|------|
| 目录 | `uni-vue3-web/` |
| 框架 | UniApp + Vue 3 + TypeScript |
| 状态管理 | Pinia + persistedstate |
| 构建工具 | Vite 5 |
| Markdown | markdown-it |
| 发布平台 | 微信小程序 / H5 / 支付宝小程序 / 抖音小程序等 |

---

## App端技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 跨端框架 | UniApp | 3.0.0-50007 | Vue 3 生态，一套代码多端发布 |
| 核心框架 | Vue | 3.4.21 | Composition API |
| 状态管理 | Pinia | 2.1.7 | 模块化状态管理 |
| 持久化 | pinia-plugin-persistedstate | 3.2.1 | Store 本地持久化 |
| Markdown | markdown-it | 14.1.0 | 文章内容渲染 |
| CSS | Sass | 1.101.0 | 预处理器 |
| 国际化 | vue-i18n | 9.1.9 | 中/英双语 |
| 构建工具 | Vite | 5.2.8 | 快速开发构建 |

---

## App端目录结构

```
uni-vue3-web/src/
├── api/            # API 接口层
│   ├── article.js  # 文章接口
│   ├── category.js # 分类接口
│   ├── tag.js      # 标签接口
│   ├── photo.js    # 相册接口
│   ├── talk.js     # 说说接口
│   ├── link.js     # 友链接口
│   ├── like.js     # 点赞接口
│   ├── message.js  # 消息接口
│   ├── user.js     # 用户接口
│   ├── blog.js     # 博客配置接口
│   ├── archives.js # 归档接口
│   └── album.js    # 相册列表接口
├── components/     # 公共组件
│   ├── ArticleCard.vue    # 文章卡片
│   ├── BlogTabBar.vue     # TabBar 导航
│   ├── EmptyState.vue     # 空状态
│   └── PageHeader.vue     # 页面头部
├── config/         # 全局配置
│   └── index.js    # 基础配置
├── pages/          # 页面视图
│   ├── home/       # 首页
│   ├── article/    # 文章（列表/详情）
│   ├── category/   # 分类
│   ├── tag/        # 标签
│   ├── archives/   # 时间轴归档
│   ├── photo/      # 相册（列表/详情）
│   ├── talk/       # 说说
│   ├── link/       # 友情链接
│   ├── search/     # 搜索
│   ├── message/    # 站内消息
│   ├── login/      # 用户登录
│   └── mine/       # 个人中心
├── static/         # 静态资源
│   └── tab/        # TabBar 图标
├── stores/         # Pinia Store
│   ├── blog.js     # 博客配置状态
│   └── user.js     # 用户状态
├── utils/          # 工具函数
│   ├── request.js  # HTTP 请求封装
│   ├── format.js   # 格式化工具
│   ├── markdown.js # Markdown 渲染
│   └── url.js      # URL 工具
├── App.vue         # 根组件
├── main.js         # 入口文件
├── pages.json      # 页面路由配置
├── manifest.json   # 应用配置（小程序/H5）
├── shime-uni.d.ts  # TypeScript 声明
└── uni.scss        # 全局样式变量
```

---

## App端核心功能

### 1. 文章模块
- 文章列表展示（分页 + 瀑布流）
- 文章详情（Markdown 渲染 + 代码高亮）
- 分类/标签筛选
- 时间轴归档

### 2. 互动模块
- 文章点赞
- 说说浏览与点赞
- 站内消息

### 3. 媒体模块
- 相册列表
- 照片详情
- 友情链接

### 4. 用户模块
- 用户登录（复用后端 Sa-Token 认证）
- 个人中心
- 搜索功能

---

## 构建与运行

### 开发模式

```bash
cd uni-vue3-web
npm install

# H5 开发
npm run dev:h5

# 微信小程序开发
npm run dev:mp-weixin

# 支付宝小程序开发
npm run dev:mp-alipay
```

### 构建模式

```bash
# H5 构建
npm run build:h5

# 微信小程序构建
npm run build:mp-weixin

# 支付宝小程序构建
npm run build:mp-alipay
```

---

## 与后端接口适配

App端复用后端统一 API 接口，无需额外开发：

| 接口模块 | API 前缀 |
|----------|----------|
| 文章 | `/api/articles` |
| 分类 | `/api/categories` |
| 标签 | `/api/tags` |
| 相册 | `/api/photos` |
| 说说 | `/api/talks` |
| 友链 | `/api/links` |
| 用户 | `/api/users` |
| 消息 | `/api/messages` |

---

## App端验证清单

- [ ] `npm install` 安装成功
- [ ] `npm run dev:h5` H5 开发模式正常运行
- [ ] `npm run dev:mp-weixin` 微信小程序开发模式正常
- [ ] `npm run build:h5` H5 构建成功
- [ ] `npm run build:mp-weixin` 微信小程序构建成功
- [ ] 首页文章列表正常加载
- [ ] 文章详情 Markdown 渲染正常
- [ ] 分类/标签筛选功能正常
- [ ] 用户登录功能正常
- [ ] 文章点赞功能正常
- [ ] 相册浏览功能正常
