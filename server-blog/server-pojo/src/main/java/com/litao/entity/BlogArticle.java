package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("blog_article")
public class BlogArticle {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("article_title")
    private String articleTitle;

    @TableField("author_id")
    private Integer authorId;

    @TableField("category_id")
    private Integer categoryId;

    @TableField("article_content")
    private String articleContent;

    @TableField("article_cover")
    private String articleCover;

    @TableField("is_top")
    private Integer isTop;

    @TableField("status")
    private Integer status;

    @TableField("type")
    private Integer type;

    @TableField("origin_url")
    private String originUrl;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;
    //访问次数
    @TableField("view_times")
    private Integer viewTimes;

    @TableField("article_description")
    private String articleDescription;

    @TableField("thumbs_up_times")
    private Integer thumbsUpTimes;

    @TableField("reading_duration")
    private Double readingDuration;

    @TableField("article_order")
    private Integer articleOrder;

}
