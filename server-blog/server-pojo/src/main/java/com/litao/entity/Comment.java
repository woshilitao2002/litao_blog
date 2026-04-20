package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("blog_comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long parentId;
    
    private Integer type;
    
    private Long forId;
    
    private Long fromId;
    
    private String fromName;
    
    private String fromAvatar;
    
    private Long toId;
    
    private String toName;
    
    private String toAvatar;
    
    private String content;
    
    private Integer thumbsUp;
    
    private String ip;
    
    private String ipAddress;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于存储回复列表
    @TableField(exist = false)
    private List<Comment> replyList;
}
