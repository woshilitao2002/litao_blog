package com.litao.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.annotation.Idempotent;
import com.litao.dto.BlogArticleDto;
import com.litao.entity.BlogArticle;
import com.litao.entity.BlogArticleTag;
import com.litao.entity.BlogCategory;
import com.litao.entity.BlogTag;
import com.litao.entity.User;
import com.litao.service.ArticleCategoryService;
import com.litao.service.ArticleService;
import com.litao.service.ArticleTagService;
import com.litao.service.BlogArticleTagService;
import com.litao.service.LikeThumbsService;
import com.litao.service.MessageService;
import com.litao.service.UserInfoService;
import com.litao.utils.MinioUtil;
import com.litao.vo.BlogArticleVo;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/articles")
@Slf4j
public class ArticleController {

    @Autowired
    private MinioUtil minioUtil;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticleCategoryService articleCategoryService;
    @Autowired
    private ArticleTagService articleTagService;
    @Autowired
    private BlogArticleTagService blogArticleTagService;
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private LikeThumbsService likeThumbsService;
    @Autowired
    private MessageService messageService;

    // ==================== 前台接口 ====================

    /** 前台文章列表 */
    @GetMapping("/blogWeb/list")
    public Result getBlogArticleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "5") Integer pageSize) {

        Page<BlogArticle> page = new Page<>(pageNum, pageSize);
        QueryWrapper<BlogArticle> qw = new QueryWrapper<>();
        qw.eq("status", 1).orderByAsc("is_top").orderByAsc("article_order").orderByAsc("view_times");

        IPage<BlogArticle> articlePage = articleService.page(page, qw);
        articlePage.getRecords().forEach(article -> {
            log.info("文章访问次数:"+article.getViewTimes());
        });
        List<BlogArticleVo> voList = articlePage.getRecords().stream().map(article -> {
            BlogArticleVo vo = new BlogArticleVo();
            vo.setBlogArticle(article);

            // 分类名
            if (article.getCategoryId() != null) {
                BlogCategory category = articleCategoryService.getById(article.getCategoryId());
                if (category != null) vo.setCategoryName(category.getCategoryName());
            }

            // 标签名列表
            vo.setTagNameList(getTagNamesByArticleId(article.getId()));

            // 点赞数 + 访问量
            vo.setLikeCount(likeThumbsService.getLikeCount(1, article.getId()));
            vo.setViewCount(articleService.getRealViewCount(article.getId()));

            return vo;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("total", articlePage.getTotal());
        result.put("records", voList);
        return Result.sccuess("获取前台文章列表", result);
    }

    /** 前台文章搜索（标题模糊匹配） */
    @GetMapping("/blogWeb/search")
    public Result searchBlogArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.sccuess("请输入关键词", java.util.Collections.emptyMap());
        }

        QueryWrapper<BlogArticle> qw = new QueryWrapper<>();
        qw.eq("status", 1)
          .like("article_title", keyword.trim())
          .orderByDesc("create_time");

        IPage<BlogArticle> articlePage = articleService.page(new Page<>(pageNum, pageSize), qw);

        List<Map<String, Object>> records = articlePage.getRecords().stream().map(article -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", article.getId());
            map.put("title", article.getArticleTitle());
            map.put("description", article.getArticleDescription() != null ? article.getArticleDescription() : "");
            map.put("cover", article.getArticleCover());
            map.put("createTime", article.getCreateTime());
            map.put("categoryId", article.getCategoryId());
            if (article.getCategoryId() != null) {
                BlogCategory c = articleCategoryService.getById(article.getCategoryId());
                map.put("categoryName", c != null ? c.getCategoryName() : "");
            }
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("total", articlePage.getTotal());
        result.put("records", records);
        return Result.sccuess(result);
    }

    // ==================== 后台 CRUD ====================

    /** 上传文章背景图 */
    @SaCheckPermission("article:add")
    @PostMapping("/upload")
    public Result upload(MultipartFile file) {
        log.info("上传的文件: {}", file);
        if (file == null) return Result.error("上传文件不能为空");

        Map<String, String> result = minioUtil.uploadFile(file);
        return result != null ? Result.sccuess("上传成功", result) : Result.error("上传失败");
    }

    /** 新增文章 */
    @SaCheckPermission("article:add")
    @PostMapping("/add")
    @Idempotent(timeout = 1)
    @Transactional(rollbackFor = Exception.class)
    public Result addArticle(@RequestBody BlogArticleDto dto) {
        log.info("新增文章: {}", dto);
        if (dto == null) return Result.error("新增文章不能为空");

        // 1. 解析分类（自动创建新分类）
        Integer categoryId = resolveCategory(dto.getCategory());
        if (categoryId == null) return Result.error("分类不能为空");

        // 2. 批量解析标签（去重+自动创建新标签）
        List<BlogTag> tags = resolveTags(dto.getTagLists());

        // 3. 构建并保存文章
        BlogArticle article = new BlogArticle();
        BeanUtils.copyProperties(dto, article, "id", "category", "tagLists");
        article.setCategoryId(categoryId);
        article.setCreateTime(new Date());
        articleService.save(article);

        // 4. 保存文章-标签关联
        saveArticleTagRelations(article.getId(), tags);

        // 5. 推送 SSE 消息（用 FastJSON 序列化，防止标题特殊字符破坏 JSON）
        com.alibaba.fastjson.JSONObject msg = new com.alibaba.fastjson.JSONObject();
        msg.put("articleId", article.getId());
        msg.put("title", article.getArticleTitle() != null ? article.getArticleTitle() : "未知文章");
        messageService.sendGroupMessage(msg.toJSONString());

        return Result.sccuess("新增成功");
    }

    /** 文章列表（后台管理） */
    @GetMapping("/list")
    public Result getArticleList(
            @RequestParam(required = false) String articleTitle,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isTop,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        QueryWrapper<BlogArticle> qw = new QueryWrapper<>();
        Optional.ofNullable(articleTitle).filter(t -> !t.trim().isEmpty()).ifPresent(t -> qw.like("article_title", t));
        Optional.ofNullable(categoryId).filter(id -> id != 0).ifPresent(id -> qw.eq("category_id", id));
        Optional.ofNullable(status).filter(s -> s != 0).ifPresent(s -> qw.eq("status", s));
        Optional.ofNullable(isTop).filter(t -> t != 0).ifPresent(t -> qw.eq("is_top", t));
        qw.orderByDesc("create_time");

        IPage<BlogArticle> articlePage = articleService.page(new Page<>(pageNum, pageSize), qw);

        List<Map<String, Object>> records = articlePage.getRecords().stream().map(article -> {
            Map<String, Object> map = convertToMap(article);

            if (article.getCategoryId() != null)
                map.put("category", articleCategoryService.getById(article.getCategoryId()));

            if (article.getAuthorId() != null) {
                User author = userInfoService.getById(article.getAuthorId());
                if (author != null) author.setPassword(null);
                map.put("author", author);
            }

            map.put("tagLists", getTagsByArticleId(article.getId()));
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("total", articlePage.getTotal());
        result.put("records", records);
        return Result.sccuess("查询成功", result);
    }

    /** 删除文章 */
    @SaCheckPermission("article:delete")
    @DeleteMapping("/delete/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArticle(@PathVariable Integer id) {
        if (id == null) return Result.error("文章ID不能为空");
        if (articleService.getById(id) == null) return Result.error("文章不存在");

        // 删除标签关联 → 删除文章 → 清缓存
        blogArticleTagService.remove(new QueryWrapper<BlogArticleTag>().eq("article_id", id));
        boolean ok = articleService.removeById(id);
        if (ok) {
            articleService.clearArticleDetailCache(id);
            log.info("删除文章成功，已清除缓存: {}", id);
            return Result.sccuess("删除成功");
        }
        return Result.error("删除失败");
    }

    /** 更新置顶状态 */
    @PutMapping("/update/top")
    public Result updateArticleTop(@RequestBody Map<String, Object> params) {
        log.info("更新文章置顶状态: {}", params);

        Integer id = parseIntegerParam(params, "id");
        Integer isTop = parseIntegerParam(params, "isTop");
        if (id == null || isTop == null) return Result.error("参数不完整");

        BlogArticle article = articleService.getById(id);
        if (article == null) return Result.error("文章不存在");

        article.setIsTop(isTop);
        article.setUpdateTime(new Date());
        if (articleService.updateById(article)) {
            articleService.clearArticleDetailCache(id);
            return Result.sccuess("更新成功");
        }
        return Result.error("更新失败");
    }

    /** 文章详情（后台） */
    @GetMapping("/detail/{id}")
    public Result getArticleDetail(@PathVariable Integer id) {
        if (id == null) return Result.error("文章ID不能为空");

        Map<String, Object> detail = articleService.getArticleDetailWithCache(id);
        return detail != null ? Result.sccuess("查询成功", detail) : Result.error("文章不存在");
    }

    /** 更新文章 */
    @PutMapping("/update")
    @Idempotent(timeout = 1)
    @Transactional(rollbackFor = Exception.class)
    public Result updateArticle(@RequestBody BlogArticleDto dto) {
        log.info("更新文章: {}", dto);
        if (dto == null || dto.getId() == null) return Result.error("文章ID不能为空");

        BlogArticle existing = articleService.getById(dto.getId());
        if (existing == null) return Result.error("文章不存在");

        // 1. 解析分类
        Integer categoryId = resolveCategory(dto.getCategory());
        if (categoryId == null) return Result.error("分类不能为空");

        // 2. 批量解析标签
        List<BlogTag> tags = resolveTags(dto.getTagLists());

        // 3. 更新文章属性
        BeanUtils.copyProperties(dto, existing, "id", "category", "tagLists", "createTime", "authorId");
        existing.setCategoryId(categoryId);
        existing.setUpdateTime(new Date());
        articleService.updateById(existing);

        // 4. 先删旧关联，再建新关联（比逐条判断更简洁）
        blogArticleTagService.remove(new QueryWrapper<BlogArticleTag>().eq("article_id", existing.getId()));
        saveArticleTagRelations(existing.getId(), tags);

        // 5. 清除缓存
        articleService.clearArticleDetailCache(existing.getId());
        log.info("更新文章成功，已清除缓存: {}", existing.getId());

        return Result.sccuess("更新成功");
    }

    // ==================== 私有工具方法 ====================

    /**
     * 解析分类：存在则返回 ID，不存在且名称唯一时创建新分类
     * @return 分类ID；参数无效返回 null
     */
    private Integer resolveCategory(BlogCategory category) {
        if (category == null || category.getId() == null) return null;

        // 已存在的分类直接返回
        if (articleCategoryService.getById(category.getId()) != null) return category.getId();

        // 检查同名分类是否已存在
        QueryWrapper<BlogCategory> qw = new QueryWrapper<BlogCategory>()
                .eq("category_name", category.getCategoryName());
        if (articleCategoryService.count(qw) > 0) throw new RuntimeException("分类已存在");

        // 创建新分类
        category.setId(null);
        category.setCreateTime(new Date());
        articleCategoryService.save(category);
        return category.getId();
    }

    /**
     * 批量解析标签：一次性查出已存在的标签 → 回填ID → 批量保存新标签
     * @return 处理后的标签列表（每个标签都有有效 ID）
     */
    private List<BlogTag> resolveTags(List<BlogTag> tagLists) {
        if (tagLists == null || tagLists.isEmpty()) return Collections.emptyList();

        List<String> names = tagLists.stream().map(BlogTag::getTagName).collect(Collectors.toList());
        Map<String, BlogTag> existingMap = articleTagService.list(
                        new QueryWrapper<BlogTag>().in("tag_name", names))
                .stream().collect(Collectors.toMap(BlogTag::getTagName, t -> t, (a, b) -> a));

        List<BlogTag> toSave = new ArrayList<>();
        for (BlogTag tag : tagLists) {
            BlogTag exist = existingMap.get(tag.getTagName());
            if (exist != null) {
                tag.setId(exist.getId());          // 已存在 → 复用 ID
            } else {
                tag.setCreateTime(new Date());      // 新标签 → 准备批量插入
                toSave.add(tag);
            }
        }
        if (!toSave.isEmpty()) articleTagService.saveBatch(toSave);
        return tagLists;
    }

    /**
     * 批量保存文章-标签关联关系
     */
    private void saveArticleTagRelations(Integer articleId, List<BlogTag> tags) {
        if (tags == null || tags.isEmpty()) return;

        List<BlogArticleTag> relations = tags.stream().map(tag -> {
            BlogArticleTag at = new BlogArticleTag();
            at.setArticleId(articleId);
            at.setTagId(tag.getId());
            at.setCreateTime(new Date());
            return at;
        }).collect(Collectors.toList());

        blogArticleTagService.saveBatch(relations);
    }

    /**
     * 根据文章ID获取标签实体列表
     */
    private List<BlogTag> getTagsByArticleId(Integer articleId) {
        List<BlogArticleTag> articleTags = blogArticleTagService.list(
                new QueryWrapper<BlogArticleTag>().eq("article_id", articleId));
        if (articleTags.isEmpty()) return Collections.emptyList();

        List<Integer> tagIds = articleTags.stream()
                .map(BlogArticleTag::getTagId).collect(Collectors.toList());
        return articleTagService.list(new QueryWrapper<BlogTag>().in("id", tagIds));
    }

    /**
     * 根据文章ID获取标签名称列表
     */
    private List<String> getTagNamesByArticleId(Integer articleId) {
        return getTagsByArticleId(articleId).stream()
                .map(BlogTag::getTagName).collect(Collectors.toList());
    }

    /**
     * 从 Map 中安全解析整数参数（兼容 String/Integer 类型）
     */
    private Integer parseIntegerParam(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        if (val instanceof Integer) return (Integer) val;
        if (val instanceof String) {
            try { return Integer.parseInt((String) val); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    /**
     * 将文章实体转换为 Map（用于列表展示）
     */
    private Map<String, Object> convertToMap(BlogArticle article) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", article.getId());
        map.put("articleTitle", article.getArticleTitle());
        map.put("authorId", article.getAuthorId());
        map.put("categoryId", article.getCategoryId());
        map.put("articleContent", article.getArticleContent());
        map.put("articleCover", article.getArticleCover());
        map.put("isTop", article.getIsTop());
        map.put("status", article.getStatus());
        map.put("type", article.getType());
        map.put("originUrl", article.getOriginUrl());
        map.put("createTime", article.getCreateTime());
        map.put("updateTime", article.getUpdateTime());
        map.put("viewTimes", articleService.getRealViewCount(article.getId()));
        map.put("articleDescription", article.getArticleDescription());
        map.put("thumbsUpTimes", article.getThumbsUpTimes());
        map.put("readingDuration", article.getReadingDuration());
        map.put("order", article.getArticleOrder());
        return map;
    }
}
