package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.Result;
import com.litao.entity.BlogArticle;

import java.util.Map;

public interface ArticleService extends IService<BlogArticle> {

//    Boolean addViewCount(Integer id,String ip);
    
    /**
     * 获取文章的真实访问量（MySQL + Redis 增量）
     * @param articleId 文章ID
     * @return 真实访问量
     */
    Integer getRealViewCount(Integer articleId);
    
    /**
     * 同步文章访问量到数据库
     */
    void syncArticleViewCounts();
    
    /**
     * 获取文章详情（带缓存）
     * @param id 文章ID
     * @return 文章详情Map
     */
    Map<String, Object> getArticleDetailWithCache(Integer id);
    
    /**
     * 清除文章详情缓存
     * @param articleId 文章ID
     */
    void clearArticleDetailCache(Integer articleId);

    void recordArticleView(Integer id, String clientIP);

    Result getArticleListByTagId(Integer tagId, Integer pageNum, Integer pageSize);
}
