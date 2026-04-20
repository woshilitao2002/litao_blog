package com.litao.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 说说VO
 */
@Data
public class BlogTalkVo {
    
    /**
     * 说说ID
     */
    private Integer id;
    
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
     * 图片列表
     */
    private List<String> photoUrls;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;
}