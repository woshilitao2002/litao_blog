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
