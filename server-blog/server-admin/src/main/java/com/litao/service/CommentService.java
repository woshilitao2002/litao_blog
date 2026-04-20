package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.entity.Comment;
import com.litao.Result;

import java.util.List;

public interface CommentService extends IService<Comment> {
    Result getCommentsByArticleId(Long articleId);
    Result addComment(Comment comment);
    Result likeComment(Long commentId, Long userId);
    Result replyComment(Comment reply);
}
