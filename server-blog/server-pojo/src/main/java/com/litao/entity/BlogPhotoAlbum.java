package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("blog_photo_album")
public class BlogPhotoAlbum {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 相册名称
     */
    private String albumName;
    
    /**
     * 相册描述
     */
    private String description;
    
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
    
    /**
     * 相册背景图
     */
    @TableField("album_cover")
    private String albumCover;
}