package com.litao.dto;

import lombok.Data;

@Data
public class PhotoAlbumDto {
    
    /**
     * 相册ID，编辑时使用
     */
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
     * 相册封面文件
     */
    private Object cover;
    
    /**
     * 可见性 1 公开 2 私密
     */
    private Integer visibility;
    
    /**
     * 相册封面URL（用于编辑时显示）
     */
    private String coverUrl;
}