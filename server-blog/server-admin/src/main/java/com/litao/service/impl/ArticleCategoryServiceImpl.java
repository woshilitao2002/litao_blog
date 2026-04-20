package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogCategory;
import com.litao.mapper.ArticleCategoryMapper;
import com.litao.service.ArticleCategoryService;
import org.springframework.stereotype.Service;

@Service
public class ArticleCategoryServiceImpl extends ServiceImpl<ArticleCategoryMapper, BlogCategory> implements ArticleCategoryService {
}
