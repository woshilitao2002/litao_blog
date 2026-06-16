package com.litao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("blog_link")
public class BlogLink {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 网站名称 */
    private String siteName;

    /** 网站描述 */
    private String siteDesc;

    /** 网站头像 */
    private String siteAvatar;

    /** 网站URL */
    private String url;

    /** 状态：1-通过 2-待审核 3-拒绝 */
    private Integer status;

    /** 提交用户ID */
    private Long userId;

    /** 排序 */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
