package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 博客照片实体类
 */
@Data
@TableName("blog_photo")
public class BlogPhoto {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 相册ID
     */
    @TableField("album_id")
    private Integer albumId;

    /**
     * 照片地址
     */
    private String url;

    /**
     * 状态 1 正常 2 回收站状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private Date createdTime;

    /**
     * 修改时间
     */
    @TableField("update_time")
    private Date updateTime;
}