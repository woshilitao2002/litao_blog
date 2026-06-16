package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.litao.Result;
import com.litao.constant.RabbitMqConstant;
import com.litao.constant.RedisConstant;
import com.litao.entity.BlogArticle;
import com.litao.mapper.ArticleMapper;
import com.litao.service.ArticleService;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, BlogArticle> implements ArticleService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private ArticleDetailCacheService articleDetailCacheService;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 获取文章的真实访问量（MySQL + Redis 增量）
     * 优化：直接委托给 ArticleDetailCacheService，消除重复代码
     */
    @Override
    public Integer getRealViewCount(Integer articleId) {
        return articleDetailCacheService.getRealViewCount(articleId);
    }

    /**
     * 记录文章访问（异步发送到 MQ）
     * 优化：增加消息发送失败的降级策略，直接写入Redis
     */
    @Override
    public void recordArticleView(Integer id, String clientIP) {
        String message = id + ":" + clientIP;
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstant.EXCHANGE_NAME, RabbitMqConstant.ROUTING_KEY, message);
        } catch (Exception e) {
            log.error("RabbitMQ 发送失败，执行降级策略，直接写入 Redis。文章ID: {}, IP: {}", id, clientIP, e);
            directRecordArticleView(id, clientIP);
        }
    }
    
    /**
     * 直接记录文章访问到Redis（降级策略）
     */
    private void directRecordArticleView(Integer articleId, String clientIP) {
        String ipKey = RedisConstant.IP_KEY_ARTICLE + articleId + ":" + clientIP;
        String viewKey = RedisConstant.IP_KEY_ARTICLE_VIEW + articleId;
        String hllKey = RedisConstant.ARTICLE_UV_HLL + articleId;
        String changedSetKey = RedisConstant.ARTICLE_VIEW_CHANGED_SET;
        
        long currentTime = System.currentTimeMillis() / 1000;
        
        Object existingTime = redisUtils.getCacheObject(ipKey);
        if (existingTime != null) {
            long lastTime = Long.parseLong(existingTime.toString());
            if (currentTime - lastTime < 60) {
                log.debug("降级模式：IP {} 在1分钟内已访问过文章 {}，跳过计数", clientIP, articleId);
                return;
            }
        }
        
        redisUtils.setCacheObject(ipKey, currentTime, 5L, TimeUnit.MINUTES);
        redisUtils.addUV(hllKey, clientIP);
        redisUtils.increment(viewKey);
        redisUtils.expire(viewKey, 24, TimeUnit.HOURS);
        redisUtils.addToSet(changedSetKey, String.valueOf(articleId));
        
        log.debug("降级模式：文章访问记录成功，文章ID: {}, IP: {}", articleId, clientIP);
    }

    /**
     * 数据同步逻辑 (由定时任务调用)
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncArticleViewCounts() {
        log.info("------ [定时任务] 开始同步文章访问量到数据库 ------");
        try {
            Set<Object> articleIds = redisUtils.getSetMembers(RedisConstant.ARTICLE_VIEW_CHANGED_SET);
            if (articleIds == null || articleIds.isEmpty()) {
                log.info("------ [定时任务] 没有需要同步的文章访问量数据 ------");
                return;
            }

            log.info("------ [定时任务] 找到 {} 篇文章有新增访问量 ------", articleIds.size());
            int successCount = 0;
            int failCount = 0;

            for (Object articleIdObj : articleIds) {
                try {
                    Integer articleId = Integer.parseInt(articleIdObj.toString());
                    String key = RedisConstant.IP_KEY_ARTICLE_VIEW + articleId;

                    Object countObj = redisUtils.getCacheObject(key);
                    if (countObj == null) {
                        redisUtils.removeFromSet(RedisConstant.ARTICLE_VIEW_CHANGED_SET, articleIdObj);
                        continue;
                    }

                    long increment = Long.parseLong(countObj.toString());
                    if (increment <= 0) {
                        redisUtils.removeFromSet(RedisConstant.ARTICLE_VIEW_CHANGED_SET, articleIdObj);
                        continue;
                    }

                    // 更新 MySQL
                    int rows = baseMapper.updateViewCount(articleId, increment);
                    if (rows > 0) {
                        redisUtils.delete(key);
                        redisUtils.removeFromSet(RedisConstant.ARTICLE_VIEW_CHANGED_SET, articleIdObj);
                        successCount++;
                        log.info("------ [定时任务] 文章 {} 同步成功，新增: {} 次访问 ------", articleId, increment);
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("------ [定时任务] 处理文章 {} 时发生异常 ------", articleIdObj, e);
                }
            }
            log.info("------ [定时任务] 文章访问量同步完成，成功: {}, 失败: {} ------", successCount, failCount);
        } catch (Exception e) {
            log.error("------ [定时任务] 文章访问量同步失败 ------", e);
        }
    }

    @Override
    public Map<String, Object> getArticleDetailWithCache(Integer id) {
        return articleDetailCacheService.getArticleDetailWithCache(id);
    }

    @Override
    public void clearArticleDetailCache(Integer articleId) {
        articleDetailCacheService.clearArticleDetailCache(articleId);
    }

    public void debugArticleViewCount(Integer articleId) {
        String viewKey = RedisConstant.IP_KEY_ARTICLE_VIEW + articleId;
        String setKey = RedisConstant.ARTICLE_VIEW_CHANGED_SET;

        Object viewCount = redisUtils.getCacheObject(viewKey);
        Set<Object> changedSet = redisUtils.getSetMembers(setKey);

        log.info("===== 文章 {} 访问量调试信息 =====", articleId);
        log.info("访问量Key: {}", viewKey);
        log.info("访问量值: {}", viewCount);
        log.info("是否在变更Set中: {}", changedSet != null && changedSet.contains(String.valueOf(articleId)));
        log.info("变更Set大小: {}", changedSet != null ? changedSet.size() : 0);
        log.info("====================================");
    }

    @Override
    public Result getArticleListByTagId(Integer tagId, Integer pageNum, Integer pageSize) {
        // 1. 创建分页对象，传入当前页码和每页条数
        Page<BlogArticle> page = new Page<>(pageNum, pageSize);

        // 2. 将 page 对象作为第一个参数传给 Mapper
        IPage<BlogArticle> articlePage = articleMapper.selectArticlesByTagId(page, tagId);

        // 3. 返回分页结果（articlePage 中包含了 records 数据列表、total 总条数等信息）
        return Result.sccuess("获取文章列表成功", articlePage);
    }
}