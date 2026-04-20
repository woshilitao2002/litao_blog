package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.entity.BlogArticle;

public interface ArticleService extends IService<BlogArticle> {
    Boolean addViewCount(Integer id,String ip);
}
