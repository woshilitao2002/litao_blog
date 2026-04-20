package com.litao.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 照片DTO
 */
@Data
public class PhotoDto {
    
    /**
     * 相册ID
     */
    private Integer albumId;
    
    /**
     * 照片文件列表
     */
    private List<MultipartFile> files;
    
    /**
     * 照片状态
     */
    private Integer status;
}