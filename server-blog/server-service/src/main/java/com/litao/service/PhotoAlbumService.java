package com.litao.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.PhotoAlbumDto;
import com.litao.entity.BlogPhotoAlbum;

import java.util.Map;

public interface PhotoAlbumService {
    
    /**
     * 分页查询相册列表
     * @param page 分页参数
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    IPage<Map<String, Object>> getAlbumList(Page<BlogPhotoAlbum> page, String keyword);
    
    /**
     * 创建相册
     * @param photoAlbumDto 相册信息
     * @return 创建结果
     */
    boolean createAlbum(PhotoAlbumDto photoAlbumDto);
    
    /**
     * 更新相册
     * @param photoAlbumDto 相册信息
     * @return 更新结果
     */
    boolean updateAlbum(PhotoAlbumDto photoAlbumDto);
    
    /**
     * 删除相册
     * @param id 相册ID
     * @return 删除结果
     */
    boolean deleteAlbum(Integer id);
    
    /**
     * 根据ID获取相册详情
     * @param id 相册ID
     * @return 相册详情
     */
    Object getAlbumDetail(Integer id);
    
    /**
     * 检查相册名是否已存在
     * @param albumName 相册名
     * @param excludeId 排除的相册ID（编辑时使用）
     * @return 是否存在
     */
    boolean isAlbumNameExists(String albumName, Integer excludeId);
}