package com.litao.dto;

import lombok.Data;
import java.util.List;

/**
 * 说说DTO
 */
@Data
public class BlogTalkDto {

    /**
     * 说说内容
     */
    private String content;

    /**
     * 说说状态：1 公开 2 私密
     */
    private Integer status;

    /**
     * 图片列表
     */
    private List<String> photoUrls;
}