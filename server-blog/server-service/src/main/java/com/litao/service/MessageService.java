package com.litao.service;

import com.litao.Result;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpSession;

/**
 * SSE 消息推送服务
 */
public interface MessageService {

    /**
     * 私聊：向指定用户发送消息
     */
    Result sendMessage(Long id, String message);

    /**
     * 群发消息
     */
    Result sendGroupMessage(String message);

    /**
     * 创建 SSE 连接（游客）
     */
    SseEmitter createSseGuest(HttpSession session);

    /**
     * 创建 SSE 连接（已登录用户）
     */
    SseEmitter createSseUser(Long id);

    /**
     * 清理失效连接
     */
    void cleanDeadEmitters();

    /**
     * 标记某条群发消息为已读（根据 articleId 查找 msgId 并写入 Redis）
     */
    Result markRead(Long userId, Long articleId);

    int getOnlineCount();

    /** 通知指定用户被强制下线 */
    void kickUser(Long userId);
}
