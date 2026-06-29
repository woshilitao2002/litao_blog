package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 说说实体类
 */
@Data
@TableName("blog_talk")
public class BlogTalk {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 发布说说的用户id
     */
    private Integer userId;

    /**
     * 说说内容
     */
    private String content;

    /**
     * 说说状态：1 公开 2 私密 3 回收站
     */
    private Integer status;

    /**
     * 是否置顶：1 置顶 2 不置顶
     */
    private Integer isTop;

    /**
     * 点赞次数
     */
    private Integer likeTimes;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField("updated_time")
    private LocalDateTime updatedTime;
}