package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言板消息实体
 */
@Data
@TableName("blog_message")
public class BlogMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（游客为null） */
    @TableField("user_id")
    private Long userId;

    /** 昵称 */
    @TableField("nick_name")
    private String nickName;

    /** 头像URL */
    private String avatar;

    /** 留言内容 */
    private String message;

    /** 标签 */
    private String tag;

    /** 背景色 */
    @TableField("bg_color")
    private String bgColor;

    /** 背景图片URL */
    @TableField("bg_url")
    private String bgUrl;

    /** 文字颜色 */
    private String color;

    /** 字体大小 */
    @TableField("font_size")
    private Integer fontSize;

    /** 字体粗细 */
    @TableField("font_weight")
    private Integer fontWeight;

    /** 点赞数 */
    @TableField("like_times")
    private Integer likeTimes;

    /** IP地址 */
    private String ip;

    /** IP所在地 */
    @TableField("ip_address")
    private String ipAddress;

    /** 状态：1-正常 2-隐藏 3-删除 */
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /** 非数据库字段：当前用户是否点赞 */
    @TableField(exist = false)
    private Boolean isLike;

    /** 非数据库字段：回复数 */
    @TableField(exist = false)
    private Integer commentTotal;
}
