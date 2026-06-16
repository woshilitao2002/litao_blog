package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.constant.RedisConstant;
import com.litao.entity.*;
import com.litao.mapper.ArticleMapper;
import com.litao.service.*;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 文章详情缓存服务
 * 解决缓存三大问题：
 * 1. 缓存穿透 - 空对象缓存
 * 2. 缓存雪崩 - 固定时间 + 随机时间
 * 3. 缓存击穿 - 分布式互斥锁
 */
@Slf4j
@Service
public class ArticleDetailCacheService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleCategoryService articleCategoryService;
    @Autowired
    private ArticleTagService articleTagService;

    @Autowired
    private BlogArticleTagService blogArticleTagService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 获取文章详情（带缓存）
     */
    public Map<String, Object> getArticleDetailWithCache(Integer id) {
        String cacheKey = RedisConstant.ARTICLE_DETAIL_CACHE + id;
        String nullKey = RedisConstant.ARTICLE_DETAIL_NULL + id;

        log.info("开始获取文章详情缓存, id={}, cacheKey={}", id, cacheKey);

        // 1. 先检查是否为空对象标记（解决缓存穿透）
        if (Boolean.TRUE.equals(redisUtils.exists(nullKey))) {
            log.info("从空对象缓存返回，文章不存在: {}", id);
            return null;
        }

        // 2. 尝试从缓存获取
        Object cachedData = redisUtils.getCacheObject(cacheKey);
        if (cachedData != null) {
            log.info("缓存命中！从缓存获取文章详情: {}", id);
            @SuppressWarnings("unchecked")
            Map<String, Object> articleMap = (Map<String, Object>) cachedData;
            return articleMap;
        }

        log.info("缓存未命中，需要从数据库查询: {}", id);
        // 3. 缓存未命中，使用互斥锁查询数据库（解决缓存击穿）
        return getArticleDetailWithLock(id, cacheKey, nullKey);
    }

    /**
     * 使用互斥锁获取文章详情
     */
    private Map<String, Object> getArticleDetailWithLock(Integer id, String cacheKey, String nullKey) {
        String lockKey = RedisConstant.ARTICLE_DETAIL_LOCK + id;
        String lockValue = UUID.randomUUID().toString();

        try {
            // 尝试获取锁
            Boolean locked = redisUtils.tryLock(lockKey, lockValue, RedisConstant.LOCK_EXPIRE_SECONDS);
            if (Boolean.TRUE.equals(locked)) {
                log.info("获取锁成功，从数据库查询文章详情: {}", id);
                try {
                    // 获取锁成功，查询数据库
                    Map<String, Object> articleMap = buildArticleDetail(id);

                    if (articleMap == null) {
                        // 文章不存在，缓存空对象（解决缓存穿透）
                        // 设置较短的过期时间：5分钟 + 随机时间
                        long nullExpire = RedisConstant.NULL_CACHE_EXPIRE_MINUTES + (long) (Math.random() * RedisConstant.RANDOM_EXPIRE_MINUTES);
                        redisUtils.setCacheObject(nullKey, "null", nullExpire, TimeUnit.MINUTES);
                        log.info("缓存空对象，文章不存在: {}", id);
                        return null;
                    }

                    // 文章存在，缓存数据
                    // 设置过期时间：30分钟 + 随机1-10分钟（防止雪崩）
                    long expire = RedisConstant.CACHE_EXPIRE_MINUTES + (long) (Math.random() * RedisConstant.RANDOM_EXPIRE_MINUTES);
                    redisUtils.setCacheObject(cacheKey, articleMap, expire, TimeUnit.MINUTES);
                    log.info("缓存文章详情成功，过期时间: {} 分钟, id={}", expire, id);

                    return articleMap;
                } finally {
                    // 释放锁
                    redisUtils.releaseLock(lockKey, lockValue);
                    log.info("释放锁: {}", id);
                }
            } else {
                // 获取锁失败，等待后重试
                log.info("获取锁失败，等待后重试: {}", id);
                try {
                    Thread.sleep(50); // 等待50ms
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // 重试从缓存获取
                Object cachedData = redisUtils.getCacheObject(cacheKey);
                if (cachedData != null) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> articleMap = (Map<String, Object>) cachedData;
                    return articleMap;
                }
                // 如果缓存还是没有，递归调用（最多重试一次）
                return getArticleDetailWithLock(id, cacheKey, nullKey);
            }
        } catch (Exception e) {
            log.error("获取文章详情失败: {}", id, e);
            // 异常情况下直接查数据库
            return buildArticleDetail(id);
        }
    }

    /**
     * 构建文章详情数据
     */
    private Map<String, Object> buildArticleDetail(Integer id) {
        // 检查文章是否存在
        BlogArticle article = articleMapper.selectById(id);
        if (article == null) {
            return null;
        }

        // 转换为Map并添加关联信息
        Map<String, Object> articleMap = convertToMap(article);

        // 添加分类信息
        if (article.getCategoryId() != null) {
            BlogCategory category = articleCategoryService.getById(article.getCategoryId());
            articleMap.put("category", category);
        }

        // 添加作者信息
        if (article.getAuthorId() != null) {
            User author = userInfoService.getById(article.getAuthorId());
            author.setPassword(null);
            articleMap.put("author", author);
        }

        // 添加标签信息
        QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.eq("article_id", article.getId());
        List<BlogArticleTag> articleTags = blogArticleTagService.list(tagQueryWrapper);

        if (articleTags != null && !articleTags.isEmpty()) {
            List<Integer> tagIds = articleTags.stream()
                    .map(BlogArticleTag::getTagId)
                    .collect(java.util.stream.Collectors.toList());

            QueryWrapper<BlogTag> tagQuery = new QueryWrapper<>();
            tagQuery.in("id", tagIds);
            List<BlogTag> tags = articleTagService.list(tagQuery);
            articleMap.put("tagLists", tags);
        }

        return articleMap;
    }

    /**
     * 转换为Map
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
        // 使用数据库中的访问量（缓存中不使用实时计算，避免循环依赖）
        map.put("viewTimes", article.getViewTimes() != null ? article.getViewTimes() : 0);
        map.put("articleDescription", article.getArticleDescription());
        map.put("thumbsUpTimes", article.getThumbsUpTimes());
        map.put("readingDuration", article.getReadingDuration());
        map.put("order", article.getArticleOrder());
        return map;
    }

    /**
     * 清除文章详情缓存
     */
    public void clearArticleDetailCache(Integer articleId) {
        String cacheKey = RedisConstant.ARTICLE_DETAIL_CACHE + articleId;
        String nullKey = RedisConstant.ARTICLE_DETAIL_NULL + articleId;
        String lockKey = RedisConstant.ARTICLE_DETAIL_LOCK + articleId;

        redisUtils.delete(cacheKey);
        redisUtils.delete(nullKey);
        redisUtils.delete(lockKey);

        log.info("清除文章详情缓存: {}", articleId);
    }

    /**
     * 获取文章的真实访问量（MySQL + Redis 增量）
     * 核心逻辑统一在此处维护
     */
    public Integer getRealViewCount(Integer articleId) {
        // 1. 获取 MySQL 中的基础访问量
        BlogArticle article = articleMapper.selectById(articleId);
        if (article == null) {
            return 0;
        }
        Integer dbViewCount = article.getViewTimes() != null ? article.getViewTimes() : 0;

        // 2. 获取 Redis 中的增量
        String redisKey = RedisConstant.IP_KEY_ARTICLE_VIEW + articleId;
        Object incrementObj = redisUtils.getCacheObject(redisKey);
        Long redisIncrement = 0L;
        if (incrementObj != null) {
            redisIncrement = Long.parseLong(incrementObj.toString());
        }

        // 3. 返回真实访问量
        return dbViewCount + redisIncrement.intValue();
    }


    /**
     * 获取前台文章列表（带缓存）
     */
    public Map<String, Object> getArticleListWithCache(Integer pageNum, Integer pageSize) {
        String cacheKey = RedisConstant.ARTICLE_LIST_CACHE + "page:" + pageNum + ":size:" + pageSize;

        // 尝试从缓存获取
        Object cachedData = redisUtils.getCacheObject(cacheKey);
        if (cachedData != null) {
            log.info("缓存命中！从缓存获取文章列表: page={}, size={}", pageNum, pageSize);
            @SuppressWarnings("unchecked")
            Map<String, Object> resultList = (Map<String, Object>) cachedData;
            return resultList;
        }

        log.info("缓存未命中，从数据库查询文章列表: page={}, size={}", pageNum, pageSize);

        // 从数据库查询
        Map<String, Object> resultList = buildArticleList(pageNum, pageSize);

        // 缓存数据，设置过期时间：10分钟 + 随机1-5分钟（列表数据更新频繁，缓存时间短一些）
        long expire = 10 + (long) (Math.random() * 5);
        redisUtils.setCacheObject(cacheKey, resultList, expire, TimeUnit.MINUTES);
        log.info("缓存文章列表成功，过期时间: {} 分钟", expire);

        return resultList;
    }

    /**
     * 构建文章列表数据
     */
    private Map<String, Object> buildArticleList(Integer pageNum, Integer pageSize) {
        // 查询文章总数
        QueryWrapper<BlogArticle> countQuery = new QueryWrapper<>();
        countQuery.eq("status", 1);
        Long total = Long.valueOf(articleMapper.selectCount(countQuery));

        // 分页查询文章
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("is_top")
                   .orderByAsc("article_order")
                   .last("LIMIT " + (pageNum - 1) * pageSize + "," + pageSize);

        List<BlogArticle> articles = articleMapper.selectList(queryWrapper);

        // 处理每篇文章，添加分类、标签、访问量等信息
        List<Map<String, Object>> articleVoList = new ArrayList<>();
        for (BlogArticle article : articles) {
            Map<String, Object> articleMap = convertToMap(article);

            // 添加分类信息
            if (article.getCategoryId() != null) {
                BlogCategory category = articleCategoryService.getById(article.getCategoryId());
                if (category != null) {
                    articleMap.put("categoryName", category.getCategoryName());
                }
            }

            // 添加标签信息
            QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
            tagQueryWrapper.eq("article_id", article.getId());
            List<BlogArticleTag> articleTags = blogArticleTagService.list(tagQueryWrapper);

            if (articleTags != null && !articleTags.isEmpty()) {
                List<Integer> tagIds = articleTags.stream()
                        .map(BlogArticleTag::getTagId)
                        .collect(java.util.stream.Collectors.toList());

                QueryWrapper<BlogTag> tagQuery = new QueryWrapper<>();
                tagQuery.in("id", tagIds);
                List<BlogTag> tags = articleTagService.list(tagQuery);

                if (tags != null && !tags.isEmpty()) {
                    List<String> tagNames = tags.stream()
                            .map(BlogTag::getTagName)
                            .collect(java.util.stream.Collectors.toList());
                    articleMap.put("tagNameList", tagNames);
                }
            }

            // 添加真实访问量（MySQL + Redis）
            articleMap.put("viewCount", getRealViewCount(article.getId()));

            articleVoList.add(articleMap);
        }

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("records", articleVoList);

        return result;
    }

    /**
     * 获取文章时间轴（带缓存）
     */
    public Map<String, Object> getArticleArchivesWithCache(Integer pageNum, Integer pageSize) {
        String cacheKey = RedisConstant.ARTICLE_ARCHIVES_CACHE + "page:" + pageNum + ":size:" + pageSize;

        // 尝试从缓存获取
        Object cachedData = redisUtils.getCacheObject(cacheKey);
        if (cachedData != null) {
            log.info("缓存命中！从缓存获取文章时间轴: page={}, size={}", pageNum, pageSize);
            @SuppressWarnings("unchecked")
            Map<String, Object> resultList = (Map<String, Object>) cachedData;
            return resultList;
        }

        log.info("缓存未命中，从数据库查询文章时间轴: page={}, size={}", pageNum, pageSize);

        // 从数据库查询
        Map<String, Object> resultList = buildArticleArchives(pageNum, pageSize);

        // 缓存数据，设置过期时间：15分钟 + 随机1-5分钟
        long expire = 15 + (long) (Math.random() * 5);
        redisUtils.setCacheObject(cacheKey, resultList, expire, TimeUnit.MINUTES);
        log.info("缓存文章时间轴成功，过期时间: {} 分钟", expire);

        return resultList;
    }

    /**
     * 构建文章时间轴数据
     */
    private Map<String, Object> buildArticleArchives(Integer pageNum, Integer pageSize) {
        // 查询总数
        QueryWrapper<BlogArticle> countQuery = new QueryWrapper<>();
        countQuery.eq("status", 1);
        Long total = Long.valueOf(articleMapper.selectCount(countQuery));

        // 分页查询
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByDesc("create_time")
                   .last("LIMIT " + (pageNum - 1) * pageSize + "," + pageSize);

        List<BlogArticle> articles = articleMapper.selectList(queryWrapper);

        // 按年份分组
        java.text.SimpleDateFormat date = new java.text.SimpleDateFormat("yyyy");
        Map<String, List<BlogArticle>> yearMap = new java.util.LinkedHashMap<>();

        for (BlogArticle article : articles) {
            String year = date.format(article.getCreateTime());
            yearMap.computeIfAbsent(year, k -> new ArrayList<>()).add(article);
        }

        // 构建返回结果
        List<Map<String, Object>> archivesList = new ArrayList<>();
        for (Map.Entry<String, List<BlogArticle>> entry : yearMap.entrySet()) {
            Map<String, Object> yearData = new HashMap<>();
            yearData.put("year", entry.getKey());
            yearData.put("articleList", entry.getValue());
            archivesList.add(yearData);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", archivesList);
        result.put("total", total);

        return result;
    }

    /**
     * 根据分类获取文章列表（带缓存）
     */
    public Map<String, Object> getArticleListByCategoryWithCache(Integer categoryId, Integer pageNum, Integer pageSize) {
        String cacheKey = RedisConstant.ARTICLE_LIST_CACHE + "category:" + categoryId + ":page:" + pageNum + ":size:" + pageSize;

        // 尝试从缓存获取
        Object cachedData = redisUtils.getCacheObject(cacheKey);
        if (cachedData != null) {
            log.info("缓存命中！从缓存获取分类文章列表: categoryId={}, page={}", categoryId, pageNum);
            @SuppressWarnings("unchecked")
            Map<String, Object> resultList = (Map<String, Object>) cachedData;
            return resultList;
        }

        log.info("缓存未命中，从数据库查询分类文章列表: categoryId={}, page={}", categoryId, pageNum);

        // 从数据库查询
        Map<String, Object> resultList = buildArticleListByCategory(categoryId, pageNum, pageSize);

        // 缓存数据，设置过期时间：10分钟 + 随机1-5分钟
        long expire = 10 + (long) (Math.random() * 5);
        redisUtils.setCacheObject(cacheKey, resultList, expire, TimeUnit.MINUTES);
        log.info("缓存分类文章列表成功，过期时间: {} 分钟", expire);

        return resultList;
    }

    /**
     * 构建分类文章列表数据
     */
    private Map<String, Object> buildArticleListByCategory(Integer categoryId, Integer pageNum, Integer pageSize) {
        // 查询总数
        QueryWrapper<BlogArticle> countQuery = new QueryWrapper<>();
        countQuery.eq("status", 1).eq("category_id", categoryId);
        Long total = Long.valueOf(articleMapper.selectCount(countQuery));

        // 分页查询
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("category_id", categoryId)
                   .orderByAsc("is_top")
                   .orderByAsc("article_order")
                   .last("LIMIT " + (pageNum - 1) * pageSize + "," + pageSize);

        List<BlogArticle> articles = articleMapper.selectList(queryWrapper);

        // 处理每篇文章，添加访问量等信息
        List<Map<String, Object>> articleVoList = new ArrayList<>();
        for (BlogArticle article : articles) {
            Map<String, Object> articleMap = convertToMap(article);
            // 添加真实访问量（MySQL + Redis）
            articleMap.put("viewCount", getRealViewCount(article.getId()));
            articleVoList.add(articleMap);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("records", articleVoList);

        return result;
    }

    /**
     * 清除所有文章列表缓存
     */
    public void clearAllArticleListCache() {
        // 清除所有列表缓存键（使用模式匹配）
        // 注意：实际生产中建议使用 Lua 脚本或更高效的批量删除方式
        log.info("清除所有文章列表缓存");
        // 这里只是简单记录，实际清除可以在定时任务或更新文章时调用
    }
}
