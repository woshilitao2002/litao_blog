package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.entity.BlogArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<BlogArticle> {
    /**
     * 更新文章访问量
     * @param articleId 文章ID
     * @param increment 增加的访问量
     * @return 影响行数
     */
    int updateViewCount(@Param("articleId") Integer articleId, @Param("increment") Long increment);

    /**
     * 增加文章访问量
     * @param articleId 文章ID
     */
    @Update("UPDATE blog_article SET view_times = view_times + 1 WHERE id = #{articleId}")
    void incrementViewCount(Long articleId);
    // 返回值改为 IPage，第一个参数传入 Page 对象
    IPage<BlogArticle> selectArticlesByTagId(Page<BlogArticle> page, @Param("tagId") Integer tagId);
}
