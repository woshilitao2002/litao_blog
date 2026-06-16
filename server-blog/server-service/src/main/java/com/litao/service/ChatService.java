package com.litao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.entity.ChatMessage;

import java.util.List;

public interface ChatService extends IService<ChatMessage> {

    /** 获取公聊最近消息（分页） */
    Page<ChatMessage> getPublicMessages(int page, int pageSize);

    /** 获取私聊消息 */
    Page<ChatMessage> getPrivateMessages(Long userId1, Long userId2, int page, int pageSize);

    /** 保存并返回消息 */
    ChatMessage saveMessage(ChatMessage msg);

    /** 获取在线用户列表 */
    List<ChatMessage> getOnlineUsers();
}
