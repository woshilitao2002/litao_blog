package com.litao.listener;

import com.litao.vo.OnlineUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class OnlineUserListener {

    static final Map<Long, OnlineUserVO> onlineMap = new ConcurrentHashMap<>();

    public static void addUser(OnlineUserVO vo) {
        onlineMap.put(vo.getUserId(), vo);
        log.info("[在线用户] + {}  IP={}", vo.getUsername(), vo.getIp());
    }

    public static void removeUser(Long userId) {
        onlineMap.remove(userId);
        log.info("[在线用户] - userId={}", userId);
    }

    public static List<OnlineUserVO> getOnlineUsers() {
        return new ArrayList<>(onlineMap.values());
    }
}
