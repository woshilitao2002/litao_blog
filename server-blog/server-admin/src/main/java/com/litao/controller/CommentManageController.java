package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.entity.BlogArticle;
import com.litao.entity.BlogTalk;
import com.litao.entity.Comment;
import com.litao.service.ArticleService;
import com.litao.service.BlogTalkService;
import com.litao.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 评论管理后台
 */
@RestController
@RequestMapping("/comment")
@SaCheckLogin
public class CommentManageController {

    @Autowired private CommentService commentService;
    @Autowired private ArticleService articleService;
    @Autowired private BlogTalkService talkService;

    /** 分页查询评论（含关联文章/说说标题） */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Comment> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(w -> w.like(Comment::getContent, keyword)
                          .or().like(Comment::getFromName, keyword));
        }
        qw.orderByDesc(Comment::getCreatedAt);

        Page<Comment> result = commentService.page(new Page<>(page, pageSize), qw);

        // 批量查询关联的文章/说说标题
        Set<Integer> articleIds = new HashSet<>();
        Set<Integer> talkIds = new HashSet<>();
        for (Comment c : result.getRecords()) {
            if (c.getForId() == null) continue;
            if (c.getType() == 1) articleIds.add(c.getForId().intValue());
            else if (c.getType() == 2) talkIds.add(c.getForId().intValue());
        }
        Map<Integer, String> articleTitleMap = articleIds.isEmpty() ? Collections.emptyMap() :
            articleService.listByIds(articleIds).stream()
                .collect(Collectors.toMap(BlogArticle::getId, BlogArticle::getArticleTitle, (a, b) -> a));
        Map<Integer, String> talkTitleMap = new LinkedHashMap<>();
        if (!talkIds.isEmpty()) {
            talkService.listByIds(talkIds).forEach(t -> {
                String content = t.getContent();
                talkTitleMap.put(t.getId(), content != null && content.length() > 30 ? content.substring(0, 30) + "..." : content);
            });
        }

        // 批量查询父评论内容（回复链）
        Set<Long> parentIds = result.getRecords().stream()
            .map(Comment::getParentId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> parentContentMap = parentIds.isEmpty() ? Collections.emptyMap() :
            commentService.listByIds(parentIds).stream()
                .collect(Collectors.toMap(Comment::getId, c -> c.getContent().length() > 30
                    ? c.getContent().substring(0, 30) + "..." : c.getContent(), (a, b) -> a));

        // 组装返回
        List<Map<String, Object>> records = result.getRecords().stream().map(c -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getId());
            map.put("parentId", c.getParentId());
            map.put("type", c.getType());
            map.put("forId", c.getForId());
            map.put("content", c.getContent());
            map.put("fromName", c.getFromName());
            map.put("fromAvatar", c.getFromAvatar());
            map.put("toName", c.getToName());
            map.put("thumbsUp", c.getThumbsUp());
            map.put("ip", c.getIp());
            map.put("ipAddress", c.getIpAddress());
            map.put("createdAt", c.getCreatedAt());
            if (c.getType() == 1 && c.getForId() != null) map.put("targetTitle", articleTitleMap.getOrDefault(c.getForId().intValue(), "已删除"));
            else if (c.getType() == 2 && c.getForId() != null) map.put("targetTitle", talkTitleMap.getOrDefault(c.getForId().intValue(), "已删除"));
            else map.put("targetTitle", "未知");
            // 回复链信息
            if (c.getParentId() != null) map.put("parentContent", parentContentMap.getOrDefault(c.getParentId(), "已删除"));
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", result.getTotal());
        data.put("records", records);
        return Result.sccuess(data);
    }

    @SaCheckPermission("comment:delete")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return commentService.removeById(id) ? Result.sccuess("删除成功") : Result.error("删除失败");
    }

    @SaCheckPermission("comment:delete")
    @DeleteMapping("/batch")
    public Result batchDelete(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择评论");
        commentService.removeByIds(ids);
        return Result.sccuess("删除成功");
    }
}
