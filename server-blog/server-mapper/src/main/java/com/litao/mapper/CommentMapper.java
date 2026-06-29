package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    @Select("SELECT * FROM blog_comment WHERE for_id = #{articleId} AND type = 1 ORDER BY createdAt DESC")
    List<Comment> getCommentsByArticleId(Long articleId);
}
