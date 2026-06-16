package com.litao.controller.web;

import com.litao.Result;
import com.litao.annotation.RateLimiter;
import com.litao.entity.Comment;
import com.litao.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/comments")
public class CommentWebController extends BaseWebController {
    
    @Autowired
    private CommentService commentService;
    
    @GetMapping("/{forId}")
    public Result getComments(@PathVariable("forId") Long forId,
                              @RequestParam(defaultValue = "1") Integer type) {
        return commentService.getCommentsByForId(forId, type);
    }
    
    @RateLimiter(max = 5, time = 1, message = "评论过于频繁，请稍后再试")
    @PostMapping
    public Result addComment(@Valid @RequestBody Comment comment) {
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
