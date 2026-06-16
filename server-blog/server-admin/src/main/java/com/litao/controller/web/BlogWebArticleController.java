package com.litao.controller.web;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.constant.RedisConstant;
import com.litao.entity.BlogArticle;
import com.litao.service.ArticleService;
import com.litao.service.impl.ArticleDetailCacheService;
import com.litao.utils.IpUtils;
import com.litao.utils.RedisUtils;
import com.litao.vo.BlogArchivesListVo;
import com.litao.vo.BlogArchivesVo;
import com.litao.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@Slf4j
public class BlogWebArticleController extends BaseWebController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticleDetailCacheService articleDetailCacheService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RedissonClient redissonClient;
    // 定义一个固定的锁超时时间（秒），需大于数据库查询+缓存写入的耗时
    private static final long LOCK_EXPIRE_SECONDS = 10;
    private static final Random RANDOM = new Random();
    @RequestMapping("/articles/detail/{id}")
    public Result getArticleDetail(@PathVariable("id") Integer id) {
        if (id == null || id <= 0) {
            return Result.error("文章ID参数无效");
        }

        try {
            Map<String, Object> articleMap = articleDetailCacheService.getArticleDetailWithCache(id);

            if (articleMap == null) {
                return Result.error("文章不存在");
            }

            articleMap.put("viewTimes", articleDetailCacheService.getRealViewCount(id));

            Integer authorId = (Integer) articleMap.get("authorId");
            Integer currentId = (Integer) articleMap.get("id");

            QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("author_id", authorId)
                    .ne("id", currentId)
                    .eq("status", 1)
                    .orderByDesc("create_time")
                    .last("LIMIT 5");
            List<BlogArticle> authorArticles = articleService.list(queryWrapper);

            QueryWrapper<BlogArticle> prevQuery = new QueryWrapper<>();
            prevQuery.lt("id", currentId)
                    .eq("status", 1)
                    .orderByDesc("id")
                    .last("LIMIT 1");
            BlogArticle prevArticle = articleService.getOne(prevQuery);

            QueryWrapper<BlogArticle> nextQuery = new QueryWrapper<>();
            nextQuery.gt("id", currentId)
                    .eq("status", 1)
                    .orderByAsc("id")
                    .last("LIMIT 1");
            BlogArticle nextArticle = articleService.getOne(nextQuery);

            Map<String, Object> response = new HashMap<>();
            response.put("article", articleMap);
            response.put("authorArticles", authorArticles);
            response.put("prevArticle", prevArticle);
            response.put("nextArticle", nextArticle);

            return Result.sccuess("查询成功", response);
        } catch (Exception e) {
            log.error("获取文章详情失败，文章ID: {}", id, e);
            return Result.error("获取文章详情失败");
        }
    }
    /**
     * 发表文章评论/回复
     * 

     */





    /**
     * 获取文章时间轴（带缓存）
     * */
    @GetMapping("/articles/archives")
    public Result getArticleTimeLine(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize
    ) {
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0 || pageSize > 100) {
            pageSize = 5;
        }

        try {
            Map<String, Object> result = articleDetailCacheService.getArticleArchivesWithCache(pageNum, pageSize);
            return Result.sccuess("查询成功", result);
        } catch (Exception e) {
            log.error("获取文章时间轴失败, pageNum:{}, pageSize:{}", pageNum, pageSize, e);
            return Result.error("获取文章时间轴失败");
        }
    }

    /**
     * 根据分类获取文章列表（带缓存）
     * */
    @GetMapping("/articles/category/{categoryId}")
    public Object getArticleListByCategoryId(
            @PathVariable("categoryId") Integer categoryId,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize
    ) {
        // 1. 构建缓存键
        String cacheKey = RedisConstant.ARTICLE_LIST_CACHE + categoryId + ":" + pageNum + ":" + pageSize;


        // 2. 第一次查询缓存（快速路径）
        Object cachedData = redisUtils.getCacheObject(cacheKey);
        if (cachedData != null) {
            // 如果命中了“空对象”标记，说明数据库里也没数据，直接返回
            if ("NULL".equals(cachedData)) {
                return Result.error("查询成功，但无相关数据");
            }
            // 命中正常缓存，直接返回
            JSONObject jsonObject = JSONUtil.parseObj(cachedData);
            Long total = jsonObject.getLong("total");
            List<BlogArticle> data = jsonObject.getJSONArray("data").toList(BlogArticle.class);
            return Result.sccuess("查询成功",data).put("total", total);
        }

        // 3. 缓存未命中，准备使用分布式互斥锁解决【缓存击穿】
        String lockKey = RedisConstant.REDISSON_KEY_ARTICLE + categoryId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，等待时间3秒，锁自动释放时间10秒（防止死锁）
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (isLocked) {
                try {
                    // 【双重检查】获取锁后，再次查询缓存，防止其他线程已经重建了缓存
                    cachedData = redisUtils.getCacheObject(cacheKey);
                    if (cachedData != null) {
                        if ("NULL".equals(cachedData)) {
                            return Result.error("查询成功，但无相关数据");
                        }
                        return (Result) cachedData;
                    }

                    // 4. 查询数据库
                    Page<BlogArticle> page = new Page<>(pageNum, pageSize);
                    QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("category_id", categoryId);
                    Page<BlogArticle> page1 = articleService.page(page, queryWrapper);

                    Result result;
                    // 5. 解决【缓存穿透】：如果数据库查询结果为空，缓存一个空对象标记
                    if (page1.getRecords().isEmpty()) {
                        // 缓存空值，并设置较短的过期时间（如5分钟），防止内存浪费
                        redisUtils.setCacheObject(cacheKey, "NULL", 5L, TimeUnit.MINUTES);
                        result = Result.sccuess("查询成功，但无相关数据").put("total", 0L);
                    } else {
                        result = Result.sccuess("查询成功", page1.getRecords()).put("total", page1.getTotal());

                        // 6. 解决【缓存雪崩】：设置基础过期时间 + 随机偏移量
                        // 假设基础时间30分钟，随机增加0-300秒（5分钟）的抖动
                        long baseExpire = 30L;
                        int randomOffset = RANDOM.nextInt(300);
                        long finalExpire = baseExpire + randomOffset / 60; // 转换为分钟
                        redisUtils.setCacheObject(cacheKey, result, finalExpire, TimeUnit.MINUTES);
//                        redisUtils.setCacheObject(cacheKey, result);
                    }
                    return result;
                } finally {
                    // 释放锁（确保只有当前持有锁的线程才能释放）
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            } else {
                // 7. 获取锁失败，说明有其他线程正在重建缓存，这里可以短暂休眠后重试，或者直接返回降级提示
                Thread.sleep(50);
                return getArticleListByCategoryId(categoryId, pageNum, pageSize); // 递归重试一次
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    @PutMapping("/addArticleViewCount/{id}")
    @RateLimiter(max = 30, time = 1, message = "访问过于频繁，请稍后再试")
    public Result addViewCount(@PathVariable("id") Integer id, HttpServletRequest request) {
        if (id == null || id <= 0) {
            return Result.error("文章ID参数无效");
        }

        String clientIP = IpUtils.getClientIP(request);
        if (clientIP == null || clientIP.isEmpty()) {
            return Result.error("无法获取客户端IP");
        }

        try {
            articleService.recordArticleView(id, clientIP);
            return Result.sccuess("访问记录成功");
        } catch (Exception e) {
            log.error("记录文章访问失败，文章ID: {}", id, e);
            return Result.error("记录访问失败");
        }
    }

    @GetMapping("/getArticleViewCount/{id}")
    public Result getArticleViewCount(@PathVariable("id") Integer id){
        if (id == null || id <= 0) {
            return Result.error("文章ID参数无效");
        }

        try {
            Integer realViewCount = articleService.getRealViewCount(id);
            return Result.sccuess("查询成功").put("viewCount", realViewCount);
        } catch (Exception e) {
            log.error("获取文章访问次数失败，文章ID: {}", id, e);
            return Result.error("获取访问次数失败");
        }
    }
    /**
     * 根据标签id获取文章列表（带缓存）
     * */
    @GetMapping("/articles/tag/{tagId}")
    public Object getArticleListByTagId(
            @PathVariable("tagId") Integer tagId,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize
    ) {

        return articleService.getArticleListByTagId(tagId, pageNum, pageSize);
    }


    /**
     * 手动触发同步文章访问量（仅用于测试）
     */
    @PostMapping("/syncArticleViewCount")
    public Result syncArticleViewCount() {
        log.info("手动触发同步文章访问量");
        // 注意：这里需要转换为 ArticleServiceImpl 才能调用 syncArticleViewCounts
        if (articleService instanceof com.litao.service.impl.ArticleServiceImpl) {
            ((com.litao.service.impl.ArticleServiceImpl) articleService).syncArticleViewCounts();
            return Result.sccuess("同步任务已触发，请查看日志");
        }
        return Result.error("同步失败");
    }

    /**
     * 调试文章访问量（仅用于测试）
     */
    @GetMapping("/debugArticleViewCount/{id}")
    public Result debugArticleViewCount(@PathVariable("id") Integer id) {
        if (articleService instanceof com.litao.service.impl.ArticleServiceImpl) {
            ((com.litao.service.impl.ArticleServiceImpl) articleService).debugArticleViewCount(id);
            return Result.sccuess("调试信息已输出到日志，请查看");
        }
        return Result.error("调试失败");
    }
}
