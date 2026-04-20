package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogArticle;
import com.litao.mapper.ArticleMapper;
import com.litao.service.ArticleService;
import org.springframework.stereotype.Service;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, BlogArticle> implements ArticleService  {

    @Override
    public Boolean addViewCount(Integer id, String ip) {

        return null;
    }
}
