package com.litao.controller.web;

import com.litao.Result;
import com.litao.service.MessageService;
import com.litao.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpSession;

/**
 * SSE 消息推送控制器（薄层，业务逻辑委托给 MessageService）
 */
@RestController
@Slf4j
public class BlogMessageController extends BaseWebController {

    @Autowired
    private MessageService messageService;

    /**
     * 游客连接（基于 Session Hash 生成临时 ID）
     */
    @GetMapping("/sseGuest")
    public SseEmitter sseGuest(HttpSession session) {
        return messageService.createSseGuest(session);
    }

    /**
     * 已登录用户连接（通过 token 解析 userId）
     */
    @GetMapping("/sse/connect")
    public SseEmitter sseConnect(@RequestParam String token) {
        try {
            Claims claims = JwtUtils.parseAccessToken(token);
            Long userId = ((Number) claims.get("userId")).longValue();
            log.info("[SSE] 用户端通过 token 连接, userId={}", userId);
            return messageService.createSseUser(userId);
        } catch (Exception e) {
            log.warn("[SSE] token 无效或已过期, 回退到游客模式: {}", e.getMessage());
            return messageService.createSseGuest(null);
        }
    }

    /**
     * 已登录用户连接
     */
    @GetMapping("/sse/{id}")
    public SseEmitter sse(@PathVariable Long id) {
        return messageService.createSseUser(id);
    }

    /**
     * 私聊：向指定用户发送消息
     */
    @PostMapping("/sse/send/{id}")
    public Result sendMessage(@PathVariable Long id,
                              @RequestParam String message) {
        return messageService.sendMessage(id, message);
    }

    /**
     * 群发消息
     */
    @PostMapping("/sse/sendGroup")
    public Result sendGroupMessage(@RequestParam String message) {
        return messageService.sendGroupMessage(message);
    }

    /**
     * 标记群发消息为已读（根据 articleId，通过 token 解析 userId）
     */
    @GetMapping("/sse/markRead")
    public Result markRead(@RequestParam String token,
                           @RequestParam Long articleId) {
        try {
            Claims claims = JwtUtils.parseAccessToken(token);
            Long userId = ((Number) claims.get("userId")).longValue();
            return messageService.markRead(userId, articleId);
        } catch (Exception e) {
            log.warn("[SSE] markRead token 解析失败: {}", e.getMessage());
            return Result.error("token 无效");
        }
    }

    /**
     * 每 5 分钟清理失效的 SSE 连接
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void cleanDeadEmitters() {
        messageService.cleanDeadEmitters();
    }
}
