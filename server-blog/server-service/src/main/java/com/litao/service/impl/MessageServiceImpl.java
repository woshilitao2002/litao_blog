package com.litao.service.impl;

import com.litao.Result;
import com.litao.constant.EventConstant;
import com.litao.constant.RedisConstant;
import com.litao.service.MessageService;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE 消息推送服务实现
 */
@Service
@Slf4j
public class MessageServiceImpl implements MessageService {

    @Autowired
    private RedisUtils redisUtils;

    /** 在线连接池 (userId → SseEmitter) */
    private static final ConcurrentHashMap<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public ConcurrentHashMap<Long, SseEmitter> getEmitters() {
        return emitters;
    }

    @Override
    public SseEmitter createSseGuest(HttpSession session) {
        Long id;
        if (session != null) {
            id = Math.abs((long) session.getId().hashCode());
        } else {
            // 无 session 时（如 token 过期回退），用随机数生成临时游客ID
            id = Math.abs((long) (System.nanoTime() + Thread.currentThread().getId()) % 100000000L);
            log.info("生成随机游客ID (无session): {}", id);
        }
        return createSse(id, EventConstant.GUEST_CONNECTED);
    }

    @Override
    public SseEmitter createSseUser(Long id) {
        return createSse(id, EventConstant.USER_CONNECTED);
    }

    // ========== 连接管理 ==========

    /**
     * 统一创建 SSE 连接
     */
    public SseEmitter createSse(Long id, String connectedEvent) {
        // 清除旧连接
        SseEmitter old = emitters.remove(id);
        if (old != null) old.complete();

        // 创建新连接（超时30分钟）
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        emitters.put(id, emitter);

        // 断开回调
        Runnable cleanup = () -> { log.info("用户 {} 断开连接", id); emitters.remove(id, emitter); };
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        // 推送离线消息并清空队列
        pushOfflineAndClear(id, emitter);

        // 发送初始连接消息
        try { emitter.send(SseEmitter.event().name(connectedEvent).data("连接成功, ID: " + id)); }
        catch (IOException e) { log.error("发送初始消息失败: {}", id, e); }

        return emitter;
    }

    @Override
    public Result sendMessage(Long id, String message) {
        // 纯文本消息需要 XSS 防护
        String safeMsg = isJson(message) ? message : escapeHtml(message);
        if (tryPush(id, EventConstant.PRIVATE_CHAT, safeMsg)) {
            return Result.sccuess("发送成功");
        }
        saveOfflineMsg(id, safeMsg);
        return Result.error("用户不在线");
    }

    @Override
    public Result sendGroupMessage(String message) {
        // JSON 格式消息不需要 HTML 转义（SSE data 字段天然安全）
        String safeMsg = isJson(message) ? message : escapeHtml(message);
        String msgId = UUID.randomUUID().toString().substring(0, 8);
        asyncBroadcast(msgId, safeMsg);
        return Result.sccuess("消息已发送");
    }

    /**
     * 异步广播群发消息
     */
    @Async("sseExecutor")
    public void asyncBroadcast(String msgId, String message) {
        log.info("asyncBroadcast 线程: {}", Thread.currentThread().getName());

        // 1. 先将消息存入全局广播队列（7天过期）
        redisUtils.addListData(RedisConstant.GLOBAL_BROADCAST_QUEUE, msgId + "::" + message);
        redisUtils.expire(RedisConstant.GLOBAL_BROADCAST_QUEUE, 7, java.util.concurrent.TimeUnit.DAYS);
        log.info("群发消息 {} 已存入全局广播队列", msgId);

        // 2. 遍历所有在线用户推送
        for (Map.Entry<Long, SseEmitter> entry : emitters.entrySet()) {
            Long userId = entry.getKey();
            SseEmitter emitter = entry.getValue();
            try {
                emitter.send(SseEmitter.event().name(EventConstant.GROUP_CHAT).data(message));
                markUserRead(userId, msgId);
                log.debug("群发成功 -> 用户 {}, 消息 {}", userId, msgId);
            } catch (IOException e) {
                log.warn("群发推送失败, 用户 {} 可能已断开, 消息 {}", userId, msgId);
                emitters.remove(userId, emitter);
            }
        }
        log.info("群发消息 {} 处理完成, 当前在线用户: {}", msgId, emitters.size());
    }

    /**
     * 标记用户已读取某条群发消息（Redis Set，7 天过期）
     */
    private void markUserRead(Long userId, String msgId) {
        String key = RedisConstant.GLOBAL_MSG_READ_PREFIX + userId;
        redisUtils.addToSet(key, msgId);
        redisUtils.expire(key, 7, java.util.concurrent.TimeUnit.DAYS);
    }

    private void markArticleRead(Long userId, Long articleId) {
        String key = RedisConstant.GLOBAL_MSG_READ_PREFIX + "article:" + userId;
        redisUtils.addToSet(key, articleId.toString());
        redisUtils.expire(key, 7, java.util.concurrent.TimeUnit.DAYS);
    }

    /**
     * 检查用户是否已读取某篇文章
     */
    private boolean isArticleRead(Long userId, Long articleId) {
        String key = RedisConstant.GLOBAL_MSG_READ_PREFIX + "article:" + userId;
        Set<Object> read = redisUtils.getSetMembers(key);
        return read != null && read.contains(articleId.toString());
    }

    /**
     * 尝试推送消息给在线用户
     */
    private boolean tryPush(Long id, String event, String message) {
        SseEmitter emitter = emitters.get(id);
        if (emitter == null) return false;
        try {
            emitter.send(SseEmitter.event().name(event).data(message));
            log.debug("推送给 {}", id);
            return true;
        } catch (IOException e) {
            log.warn("推送失败: {}, 视为断线", id);
            emitters.remove(id, emitter);
            return false;
        }
    }

    /**
     * 用户上线时推送离线消息并原子清空队列
     */
    public void pushOfflineAndClear(Long userId, SseEmitter emitter) {
        // === 1. 推送私聊离线消息 ===
        String offlineKey = RedisConstant.OFFLINE_MESSAGE_KEY_PREFIX + userId;
        List<String> privateMessages = redisUtils.redisStringListData(offlineKey);
        if (privateMessages != null && !privateMessages.isEmpty()) {
            int successCount = 0;
            for (String msg : privateMessages) {
                try {
                    emitter.send(SseEmitter.event().name(EventConstant.PRIVATE_OFFLINE).data(msg));
                    successCount++;
                } catch (IOException e) {
                    log.warn("私聊离线消息推送中断: {}", userId);
                    break;
                }
            }
            if (successCount >= privateMessages.size()) {
                redisUtils.deleteRedisList(offlineKey);
                log.info("用户 {} 收到并清空 {} 条私聊离线消息", userId, successCount);
            } else if (successCount > 0) {
                log.warn("用户 {} 只收到 {}/{} 条私聊离线消息, 队列保留", userId, successCount, privateMessages.size());
            }
        }
        // === 2. 推送全局广播未读消息 ===
        pushGlobalBroadcastUnread(userId, emitter);
    }

    /**
     * 推送用户未读的全局广播消息
     */
    private void pushGlobalBroadcastUnread(Long userId, SseEmitter emitter) {
        List<String> globalMessages = redisUtils.redisStringListData(RedisConstant.GLOBAL_BROADCAST_QUEUE);
        if (globalMessages == null || globalMessages.isEmpty()) return;

        String readKey = RedisConstant.GLOBAL_MSG_READ_PREFIX + userId;
        Set<Object> readMsgIds = redisUtils.getSetMembers(readKey);

        int newMsgCount = 0;
        for (String msgEntry : globalMessages) {
            String[] parts = msgEntry.split("::", 2);
            if (parts.length < 2) continue;

            String msgId = parts[0];
            String content = parts[1];

            // 1. 消息级已读检查
            if (readMsgIds != null && readMsgIds.contains(msgId)) continue;

            // 2. 文章级已读检查（用户已读该文章，不再推送）
            Long articleId = extractArticleId(content);
            if (articleId != null && isArticleRead(userId, articleId)) {
                markUserRead(userId, msgId);
                continue;
            }

            try {
                emitter.send(SseEmitter.event().name(EventConstant.GROUP_OFFLINE).data(content));
                markUserRead(userId, msgId);
                newMsgCount++;
            } catch (IOException e) {
                log.warn("全局广播消息推送中断: {}", userId);
                break;
            }
        }

        if (newMsgCount > 0) {
            log.info("用户 {} 收到 {} 条未读群发消息", userId, newMsgCount);
        }
    }

    /** 从消息内容中提取 articleId */
    private Long extractArticleId(String content) {
        try {
            // 尝试 JSON 解析
            com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(content);
            if (json.containsKey("articleId")) return json.getLong("articleId");
        } catch (Exception e) {
            // 尝试正则提取 "articleId":数字
            String[] parts = content.replace("&quot;", "\"").split("\"articleId\":");
            if (parts.length > 1) {
                try { return Long.parseLong(parts[1].replaceAll("[^0-9]", "")); }
                catch (NumberFormatException ignored) {}
            }
        }
        return null;
    }

    /** 存储离线消息 */
    private void saveOfflineMsg(Long userId, String message) {
        redisUtils.addListData(RedisConstant.OFFLINE_MESSAGE_KEY_PREFIX + userId, message);
        log.debug("存储离线消息 -> 用户 {}", userId);
    }

    /** XSS 防护：HTML 转义 */
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                     .replace("<", "&lt;")
                     .replace(">", "&gt;")
                     .replace("\"", "&quot;")
                     .replace("'", "&#39;");
    }

    /** 判断消息是否为 JSON 格式 */
    private boolean isJson(String input) {
        if (input == null || input.isEmpty()) return false;
        String trimmed = input.trim();
        return (trimmed.startsWith("{") && trimmed.endsWith("}"))
            || (trimmed.startsWith("[") && trimmed.endsWith("]"));
    }

    /**
     * 定期清理失效的 SSE 连接
     */
    public void cleanDeadEmitters() {
        int before = emitters.size();
        emitters.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (Exception e) {
                emitters.remove(id, emitter);
                log.debug("清理失效连接: {}", id);
            }
        });
        int after = emitters.size();
        if (before != after) {
            log.info("SSE连接清理: {} -> {}", before, after);
        }
    }

    @Override
    public int getOnlineCount() {
        try {
            Set<String> keys = redisUtils.keys("Authorization:login:token:*");
            return keys != null ? keys.size() : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public Result markRead(Long userId, Long articleId) {
        if (userId == null || articleId == null) {
            log.warn("markRead 参数为空");
            return Result.error("参数不能为空");
        }
        markArticleRead(userId, articleId);
        log.info("用户 {} 标记文章 {} 已读", userId, articleId);
        return Result.sccuess("标记成功");
    }

    @Override
    public void kickUser(Long userId) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("kicked").data("forceLogout"));
                emitter.complete();
                log.info("[SSE] 已通知用户端 {} 被踢出", userId);
            } catch (IOException e) {
                emitters.remove(userId, emitter);
            }
        }
    }
}
