package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.BlogArticle;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<BlogArticle> {
}
