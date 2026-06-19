package com.litao.controller;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RestController
public class SseController {

    private static final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 建立 SSE 长连接（通过 query 参数传 token）
     */
    @GetMapping("/sse/subscribe")
    public SseEmitter subscribe(@RequestParam("token") String token) {
        Object loginId = StpUtil.getLoginIdByToken(token);
        if (loginId == null) {
            return null;
        }
        Long userId = Long.parseLong(loginId.toString());
        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError(e -> emitters.remove(userId));

        log.info("[SSE] {} 已订阅通知", userId);
        return emitter;
    }

    /** 通知指定用户被强制下线 */
    public static void kick(Long userId) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("kicked").data("forceLogout"));
                emitter.complete();
                log.info("[SSE] 已通知 {} 被踢出", userId);
            } catch (Exception e) {
                emitters.remove(userId);
            }
        }
    }
}
