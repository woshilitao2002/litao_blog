package com.litao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 点赞表实体类
 */
@Data
@TableName("blog_like")
public class LikeThumbs {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 点赞类型 1-文章 2-说说 3-留言 4-评论
     */
    private Integer type;
    
    /**
     * 点赞的目标ID（文章ID、说说ID、留言ID、评论ID）
     */
    @TableField("for_id")
    private Integer forId;
    
    /**
     * 点赞用户ID
     */
    @TableField("user_id")
    private Integer userId;
    
    /**
     * 创建时间
     */
    @TableField(value = "createdAt", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updatedAt", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * IP地址
     */
    private String ip;
}
