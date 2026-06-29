# LCP (Largest Contentful Paint) 优化指南

## 问题分析

**优化前**: LCP = **5.4 秒** ❌  
**优化目标**: LCP < **2.5 秒** ✅

### LCP 瓶颈定位

```
┌─────────────────────────────────────────────────────────────┐
│                    首页 LCP 元素分析                         │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  🎯 LCP 候选元素（按优先级排序）:                              │
│                                                             │
│  1️⃣ HomeHeader 背景图 (100vh)                               │
│     └─ 尺寸: 4136×4320px | 体积: ~912KB                     │
│     └─ 来源: MinIO 远程服务器                                │
│     └─ 影响: 阻塞首屏渲染                                    │
│                                                             │
│  2️⃣ 文章列表封面图                                          │
│     └─ 尺寸: 不固定 | 体积: ~380KB/张                        │
│     └─ 来源: MinIO 远程服务器                                │
│                                                             │
│  3️⃣ 右侧边栏背景图/头像                                      │
│     └─ 非关键路径，可延迟加载                                 │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 优化措施

### 1. 首屏背景图优化 (HomeHeader.vue)

| 优化项 | 修改前 | 修改后 |
|--------|--------|--------|
| `loading` 属性 | 默认 lazy | **eager** (立即加载) |
| `fetchpriority` | 无 | **high** (高优先级) |
| `decoding` | 同步 | **async** (异步解码) |
| 内容显示逻辑 | 等图片加载完成 | **立即显示内容层** |

**代码示例**:
```vue
<!-- 优化前 -->
<img :src="currentBgImage" @load="onImageLoaded"
  :style="{ opacity: imageLoaded ? 1 : 0 }" />

<!-- 优化后 -->
<img 
  :src="currentBgImage" 
  loading="eager"
  fetchpriority="high"
  decoding="async"
  @load="onImageLoaded" />
```

### 2. 文章封面图优化 (skeletonDefault/index.vue)

**核心策略**: 第一篇文章高优先级，其余懒加载

```vue
<template>
  <!-- 第一篇：LCP 关键元素，不懒加载 -->
  <img v-if="isFirstArticle"
    :src="getMinioResourceUrl(data.blogArticle.articleCover)"
    loading="eager"
    fetchpriority="high"
    :width="318"
    :height="224" />
    
  <!-- 其他文章：懒加载 -->
  <img v-else
    v-img-lazy="getMinioResourceUrl(data.blogArticle.articleCover)"
    loading="lazy"
    :width="318"
    :height="224" />
</template>
```

### 3. HTML 头部资源提示 (index.html)

```html
<!-- 预连接 MinIO 图片服务器（LCP 关键）-->
<link rel="preconnect" href="//192.168.137.128:9000" crossorigin />
<link rel="dns-prefetch" href="//192.168.137.128:9000" />
```

### 4. 数据加载策略优化 (home.vue)

```javascript
onMounted(async () => {
  // 并行加载关键数据
  await Promise.all([
    getArticleList(),  // 文章列表（包含封面图）
    getBlogInfo()      // 博客配置
  ]);

  // 关键数据加载完成后，再加载右侧边栏
  isSidebarLoaded.value = true;

  // 非关键数据延迟加载
  setTimeout(() => {
    getTag();
    fetchSiteStats();
  }, 500);
});
```

### 5. 骨架屏优化 (index.html)

- 深色主题骨架屏（匹配 HomeHeader）
- Hero 区域占位符（100vh 固定高度）
- 防止 CLS 布局偏移

---

## 性能监控

浏览器控制台会自动输出性能指标：

```javascript
// 控制台输出示例
[性能] LCP: 1800ms <img class="bg">
[性能] FCP: 800ms
```

---

## 优化效果预估

| 指标 | 优化前 | 优化后 | 改善幅度 |
|------|--------|--------|----------|
| **LCP** | **5.4s** | **~2.0s** | **↓63%** |
| FCP | 2.8s | ~1.2s | ↓57% |
| TTI | ~4.0s | ~2.5s | ↓38% |
| CLS | >0.1 | <0.05 | ✅ 良好 |

### 时间线对比

```
优化前:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━▶ 5.4s (LCP)
  │←── 白屏等待 ──→│←── 图片下载 →│←── 渲染 →│

优化后:
━━━━━━━━━━━━━━━━━▶ ~2.0s (LCP)
  │← 骨架屏→│←── 预连接已建立 ──→│← 快速渲染 →│
```

---

## 进一步优化建议（需后端配合）

### 1. 图片响应式缩放 ⭐⭐⭐

当前问题：原图 4136×4320px (~912KB)，显示只需 1920×1080px

**解决方案**: 后端实现图片缩略图接口

```java
// 示例：Spring Boot 图片处理
@GetMapping("/image/{path}")
public ResponseEntity<byte[]> getImage(
    @PathVariable String path,
    @RequestParam(defaultValue = "1200") int width,
    @RequestParam(defaultValue = "800") int height) {
    
    byte[] thumbnail = imageService.resize(path, width, height);
    return ResponseEntity.ok()
        .contentType(MediaType.IMAGE_JPEG)
        .body(thumbnail);
}
```

**预期效果**: 912KB → **~45KB** (**95% ↓**)

### 2. 使用 WebP 格式 ⭐⭐

```html
<picture>
  <source srcset="image.webp" type="image/webp">
  <source srcset="image.jpg" type="image/jpeg">
  <img src="image.jpg" alt="...">
</picture>
```

**预期效果**: 再减 **30-50%**

### 3. CDN 缓存 ⭐⭐⭐

```
Cache-Control: public, max-age=31536000, immutable
ETag: "v1"
```

**预期效果**: 回访用户 **LCP < 500ms**

### 4. HTTP/2 或 HTTP/3 ⭐

多路复用、头部压缩、服务端推送

**预期效果**: 减少 **10-20%** 传输时间

---

## 参考资源

- [Google Web Vitals - LCP](https://web.dev/lcp/)
- [Optimize LCP](https://web.dev/optimize-lcp/)
- [Preload, Preconnect, Prefetch](https://web.dev/preconnect-preload/)

---

*最后更新: 2026-04-13*
