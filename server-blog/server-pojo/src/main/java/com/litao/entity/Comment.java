package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论实体类
 * 对应数据库表：blog_comment
 */
@Data
@TableName("blog_comment")
public class Comment {

    /**
     * 评论ID（主键，自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 父评论ID，用于构建评论回复树形结构
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 评论类型：1-文章评论，2-说说评论
     */
    @NotNull(message = "评论类型不能为空")
    private Integer type;

    /**
     * 关联目标ID（文章ID或说说ID，由type字段决定含义）
     */
    private Long forId;

    /**
     * 评论用户ID
     */
    private Long fromId;

    /**
     * 评论用户名
     */
    @TableField("from_name")
    private String fromName;

    /**
     * 评论用户头像URL
     */
    @TableField("from_avatar")
    private String fromAvatar;

    /**
     * 回复目标用户ID（评论不是回复时为NULL）
     */
    private Long toId;

    /**
     * 回复目标用户名
     */
    @TableField("to_name")
    private String toName;

    /**
     * 回复目标用户头像URL
     */
    @TableField("to_avatar")
    private String toAvatar;

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 2000, message = "评论内容不能超过2000字")
    private String content;

    /**
     * 点赞数（默认0）
     */
    @TableField("thumbs_up")
    private Integer thumbsUp;

    /**
     * 评论者IP地址
     */
    private String ip;

    /**
     * IP所在地
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 创建时间（默认CURRENT_TIMESTAMP）
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间（默认CURRENT_TIMESTAMP，更新时自动刷新）
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 非数据库字段，用于存储子回复列表（树形结构）
     */
    @TableField(exist = false)
    private List<Comment> replyList;
}
