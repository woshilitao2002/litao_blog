package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogArticleTag;
import com.litao.mapper.BlogArticleTagMapper;
import com.litao.service.BlogArticleTagService;
import org.springframework.stereotype.Service;

@Service
public class BlogArticleTagServiceImpl extends ServiceImpl<BlogArticleTagMapper, BlogArticleTag> implements BlogArticleTagService {
}
