package com.litao.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.entity.ChatMessage;
import com.litao.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 聊天历史 REST API
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /** 获取公聊历史 */
    @GetMapping("/public/history")
    public Result publicHistory(@RequestParam(name = "page", defaultValue = "1") int page,
                                @RequestParam(name = "pageSize", defaultValue = "30") int pageSize) {
        Page<ChatMessage> result = chatService.getPublicMessages(page, pageSize);
        return Result.sccuess(result);
    }

    /** 获取私聊历史 */
    @GetMapping("/private/history")
    public Result privateHistory(@RequestParam(name = "targetUserId") Long targetUserId,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "pageSize", defaultValue = "30") int pageSize) {
        try {
            Long currentUserId = StpUtil.getLoginIdAsLong();
            Page<ChatMessage> result = chatService.getPrivateMessages(currentUserId, targetUserId, page, pageSize);
            return Result.sccuess(result);
        } catch (Exception e) {
            log.warn("获取私聊历史失败: {}", e.getMessage());
            return Result.error("请先登录");
        }
    }
}
