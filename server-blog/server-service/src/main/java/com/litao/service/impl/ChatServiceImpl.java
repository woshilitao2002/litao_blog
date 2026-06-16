package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.ChatMessage;
import com.litao.mapper.ChatMessageMapper;
import com.litao.service.ChatService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatService {

    /** 在线用户缓存 */
    private static final ConcurrentHashMap<Long, ChatMessage> onlineMap = new ConcurrentHashMap<>();

    @Override
    public Page<ChatMessage> getPublicMessages(int page, int pageSize) {
        LambdaQueryWrapper<ChatMessage> qw = new LambdaQueryWrapper<>();
        qw.eq(ChatMessage::getType, 1)
          .eq(ChatMessage::getStatus, 1)
          .orderByDesc(ChatMessage::getId);
        return page(new Page<>(page, pageSize), qw);
    }

    @Override
    public Page<ChatMessage> getPrivateMessages(Long userId1, Long userId2, int page, int pageSize) {
        LambdaQueryWrapper<ChatMessage> qw = new LambdaQueryWrapper<>();
        qw.eq(ChatMessage::getType, 2)
          .eq(ChatMessage::getStatus, 1)
          .and(w -> w
              .and(w1 -> w1.eq(ChatMessage::getSenderId, userId1).eq(ChatMessage::getReceiverId, userId2))
              .or(w2 -> w2.eq(ChatMessage::getSenderId, userId2).eq(ChatMessage::getReceiverId, userId1))
          )
          .orderByDesc(ChatMessage::getId);
        return page(new Page<>(page, pageSize), qw);
    }

    @Override
    public ChatMessage saveMessage(ChatMessage msg) {
        msg.setStatus(1);
        msg.setCreatedAt(LocalDateTime.now());
        if (msg.getContentType() == null) msg.setContentType(1);
        save(msg);
        return msg;
    }

    @Override
    public List<ChatMessage> getOnlineUsers() {
        return new ArrayList<>(onlineMap.values());
    }

    public void userOnline(ChatMessage userInfo) {
        onlineMap.put(userInfo.getSenderId(), userInfo);
    }

    public void userOffline(Long userId) {
        onlineMap.remove(userId);
    }

    public boolean isOnline(Long userId) {
        return onlineMap.containsKey(userId);
    }
}
