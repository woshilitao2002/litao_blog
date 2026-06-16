package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.Result;
import com.litao.entity.Comment;
import com.litao.mapper.CommentMapper;
import com.litao.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private HttpServletRequest request;
    
    @Override
    public Result getCommentsByArticleId(Long articleId) {
        return getCommentsByForId(articleId, 1);
    }

    public Result getCommentsByForId(Long forId, Integer type) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("for_id", forId)
                   .eq("type", type)
                   .orderByDesc("created_at");
        
        List<Comment> allComments = commentMapper.selectList(queryWrapper);
        
        // 分离父评论和子评论
        List<Comment> parentComments = allComments.stream()
                .filter(comment -> comment.getParentId() == null)
                .collect(Collectors.toList());
        
        List<Comment> replyComments = allComments.stream()
                .filter(comment -> comment.getParentId() != null)
                .collect(Collectors.toList());
        
        // 构建评论树
        Map<Long, List<Comment>> replyMap = new HashMap<>();
        for (Comment reply : replyComments) {
            replyMap.computeIfAbsent(reply.getParentId(), k -> new java.util.ArrayList<>())
                   .add(reply);
        }
        
        // 为每个父评论设置回复列表
        for (Comment parent : parentComments) {
            parent.setReplyList(replyMap.getOrDefault(parent.getId(), new java.util.ArrayList<>()));
        }
        
        return Result.sccuess("获取评论成功", parentComments);
    }
    
    @Override
    public Result addComment(Comment comment) {
        // 获取IP地址
        String ip = getClientIp();
        comment.setIp(ip);
        
        // 设置时间
        LocalDateTime now = LocalDateTime.now();
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        
        // 设置点赞数
        comment.setThumbsUp(0);
        
        // 保存评论
        commentMapper.insert(comment);
        
        return Result.sccuess("评论发表成功", comment);
    }
    
    @Override
    public Result likeComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        
        comment.setThumbsUp(comment.getThumbsUp() + 1);
        commentMapper.updateById(comment);
        
        return Result.sccuess("点赞成功");
    }
    
    @Override
    public Result replyComment(Comment reply) {
        // 检查父评论是否存在
        Comment parentComment = commentMapper.selectById(reply.getParentId());
        if (parentComment == null) {
            return Result.error("回复的评论不存在");
        }
        
        // 获取IP地址
        String ip = getClientIp();
        reply.setIp(ip);
        
        // 设置时间
        LocalDateTime now = LocalDateTime.now();
        reply.setCreatedAt(now);
        reply.setUpdatedAt(now);
        
        // 设置点赞数
        reply.setThumbsUp(0);
        
        // 设置回复目标
        reply.setToId(parentComment.getFromId());
        reply.setToName(parentComment.getFromName());
        reply.setToAvatar(parentComment.getFromAvatar());
        
        // 保存回复
        commentMapper.insert(reply);
        
        return Result.sccuess("回复发表成功", reply);
    }
    
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
