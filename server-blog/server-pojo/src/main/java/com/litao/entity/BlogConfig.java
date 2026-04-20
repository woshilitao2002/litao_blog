package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@TableName("blog_config")
public class BlogConfig {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField(value = "blog_name")
    private String blogName;

    @TableField(value = "personal_tagline")
    private String personalTagline;

    @TableField(value = "gitee_url")
    private String giteeUrl;

    @TableField(value = "bilibili_url")
    private String bilibiliUrl;

    @TableField(value = "github_url")
    private String githubUrl;

    @TableField(value = "qq")
    private String qq;

    @TableField(value = "wechat")
    private String wechat;

    @TableField(value = "group_chat")
    private String groupChat;

    @TableField(value = "blog_account")
    private String blogAccount;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
    @TableField(value = "blog_avatar")
    private String blogAvatar;
    @TableField(value="avatar_bg")
    private String avatarBg;
    @TableField(value ="view_count")
    private long viewCount;
}
