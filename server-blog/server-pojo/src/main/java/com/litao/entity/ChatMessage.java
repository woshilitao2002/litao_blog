package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@TableName("blog_chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 消息类型：1-公聊 2-私聊 */
    private Integer type;

    /** 内容类型：1-文本 2-图片 */
    private Integer contentType;

    /** 发送者ID */
    private Long senderId;

    /** 发送者昵称 */
    private String senderName;

    /** 发送者头像 */
    private String senderAvatar;

    /** 接收者ID（私聊时必填） */
    private Long receiverId;

    /** 接收者昵称 */
    private String receiverName;

    /** 消息内容 */
    private String content;

    /** 状态：1-正常 2-撤回 3-删除 */
    private Integer status;

    /** 发送时间 */
    private LocalDateTime createdAt;
}
