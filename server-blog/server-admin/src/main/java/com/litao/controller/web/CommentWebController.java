package com.litao.controller.web;

import com.litao.Result;
import com.litao.entity.Comment;
import com.litao.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
public class CommentWebController extends BaseWebController {
    
    @Autowired
    private CommentService commentService;
    
    @GetMapping("/{articleId}")
    public Result getComments(@PathVariable("articleId") Long articleId) {
        return commentService.getCommentsByArticleId(articleId);
    }
    
    @PostMapping
    public Result addComment(@RequestBody Comment comment) {
        return commentService.addComment(comment);
    }
    
    @PostMapping("/like/{commentId}")
    public Result likeComment(@PathVariable("commentId") Long commentId) {
        Long userId = getCurrentUserId();
        return commentService.likeComment(commentId, userId);
    }
    
    @PostMapping("/reply")
    public Result replyComment(@RequestBody Comment reply) {
        return commentService.replyComment(reply);
    }
    
    private Long getCurrentUserId() {
        // TODO: 从session或token中获取当前用户ID
        return 1L;
    }
}
