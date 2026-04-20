package com.litao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("blog_routes")
@Data
public class BlogRoutes {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField("path")
    private String path;
    @TableField("path_name")
    private String pathName;
    @TableField("bg_image")
    private String bgImage;
}
