package com.litao.websocket;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器：从 token 获取用户信息
 */
@Slf4j
@Component
public class ChatHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String query = request.getURI().getQuery();
        if (query == null) return false;

        String token = null;
        for (String param : query.split("&")) {
            if (param.startsWith("token=")) {
                token = param.substring(6);
                break;
            }
        }

        if (token == null || token.isEmpty()) {
            log.warn("[WS] 握手失败：缺少 token");
            return false;
        }

        try {
            //根据token获取当前登录的账号id
            Object loginId = StpUtil.getLoginIdByToken(token);
            //将用户id添加到attributes中，方便后续获取
            attributes.put("userId", Long.valueOf(loginId.toString()));
            //将token添加到attributes中，方便后续获取
            attributes.put("token", token);
            log.info("[WS] 握手成功: userId={}", loginId);
            return true;
        } catch (Exception e) {
            log.warn("[WS] 握手失败：token 无效");
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}
