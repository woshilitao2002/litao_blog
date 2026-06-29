package com.litao.websocket;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.litao.entity.ChatMessage;
import com.litao.entity.User;
import com.litao.service.ChatService;
import com.litao.service.UserInfoService;
import com.litao.service.impl.ChatServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天 WebSocket 处理器
 */
@Slf4j
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Resource
    private ChatService chatService;

    @Resource
    private UserInfoService userInfoService;
    // WebSocket 会话管理，ConcurrentHashMap是一个在多线程下安全的哈希表实现
    /** userId → session */
    private static final ConcurrentHashMap<Long, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override

    public void afterConnectionEstablished(WebSocketSession session) {
        // 获取用户ID
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            try { session.close(); } catch (IOException ignored) {}
            return;
        }
        // 存储会话
        sessions.put(userId, session);

        // 加载用户信息并标记在线
        User user = userInfoService.getById(userId);
        if (user != null) {
            ChatMessage info = new ChatMessage();
            info.setSenderId(userId);
            info.setSenderName(user.getUsername());
            info.setSenderAvatar(user.getAvatar());
            // 标记用户在线
            ((ChatServiceImpl) chatService).userOnline(info);
        }

        log.info("[WS] 用户上线: userId={}, 当前在线: {}", userId, sessions.size());

        // 广播用户列表更新
        broadcastOnlineUsers();
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) return;

        try {
            JSONObject json = JSON.parseObject(message.getPayload());
            Integer chatType = json.getInteger("chatType");
            Integer contentType = json.getInteger("contentType");
            String content = json.getString("content");
            Long receiverId = json.getLong("receiverId");
            log.info("[WS] 收到消息: from={}, chatType={}, content={}", userId, chatType, content);

            if (content == null || content.isEmpty()) return;

            // 构建消息对象
            User sender = userInfoService.getById(userId);
            ChatMessage msg = new ChatMessage();
            msg.setType(chatType != null ? chatType : 1);
            msg.setContentType(contentType != null ? contentType : 1);
            msg.setSenderId(userId);
            msg.setSenderName(sender != null ? sender.getUsername() : "未知");
            msg.setSenderAvatar(sender != null ? sender.getAvatar() : "");
            msg.setReceiverId(receiverId);
            msg.setContent(content);

            // 保存到数据库
            chatService.saveMessage(msg);

            // 构建响应 JSON
            JSONObject resp = new JSONObject();
            resp.put("id", msg.getId());
            resp.put("type", msg.getType());
            resp.put("contentType", msg.getContentType());
            resp.put("senderId", msg.getSenderId());
            resp.put("senderName", msg.getSenderName());
            resp.put("senderAvatar", msg.getSenderAvatar());
            resp.put("receiverId", msg.getReceiverId());
            resp.put("content", msg.getContent());
            resp.put("createdAt", msg.getCreatedAt() != null ? msg.getCreatedAt().toString() : null);
            String respStr = resp.toJSONString();

            if (chatType == null || chatType == 1) {
                // 公聊：广播给所有在线用户
                broadcast(respStr);
            } else if (chatType == 2 && receiverId != null) {
                // 私聊：发给发送者和接收者
                sendToUser(userId, respStr);
                sendToUser(receiverId, respStr);
            }

        } catch (Exception e) {
            log.error("[WS] 消息处理异常: userId={}", userId, e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.remove(userId);
            ((ChatServiceImpl) chatService).userOffline(userId);
            log.info("[WS] 用户下线: userId={}, 当前在线: {}", userId, sessions.size());
            broadcastOnlineUsers();
        }
    }

    /** 广播消息 */
    private void broadcast(String message) {
        //把json字符串转换成TextMessage对象
        TextMessage tm = new TextMessage(message);
        //sessions.values()返回一个包含所有会话的集合

        for (WebSocketSession s : sessions.values()) {
            if (s.isOpen()) {
                try { s.sendMessage(tm); } catch (IOException e) { /* ignore */ }
            }
        }
    }

    /** 发送给特定用户 */
    private void sendToUser(Long userId, String message) {
        WebSocketSession s = sessions.get(userId);
        if (s != null && s.isOpen()) {
            try { s.sendMessage(new TextMessage(message)); } catch (IOException ignored) {}
        }
    }

    /** 广播在线用户列表 */
    private void broadcastOnlineUsers() {
        try {
            JSONObject resp = new JSONObject();
            resp.put("type", 0); // type=0 表示在线用户列表
            resp.put("onlineUsers", chatService.getOnlineUsers());
            resp.put("onlineCount", sessions.size());
            broadcast(resp.toJSONString());
        } catch (Exception e) {
            log.error("[WS] 广播在线列表失败", e);
        }
    }
}
