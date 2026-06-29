package com.litao.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.PhotoDto;
import com.litao.entity.BlogPhoto;

import java.util.List;

/**
 * 照片Service接口
 */
public interface BlogPhotoService {

    /**
     * 分页查询照片列表
     * @param page 分页参数
     * @param albumId 相册ID
     * @return 分页结果
     */
    IPage<BlogPhoto> getPhotoList(Page<BlogPhoto> page, Integer albumId);

    /**
     * 上传照片
     * @param photoDto 照片信息
     * @return 上传结果
     */
    boolean uploadPhotos(PhotoDto photoDto);

    /**
     * 删除照片（移至回收站）
     * @param id 照片ID
     * @return 删除结果
     */
    boolean deletePhoto(Integer id);

    /**
     * 恢复照片
     * @param id 照片ID
     * @return 恢复结果
     */
    boolean restorePhoto(Integer id);

    /**
     * 彻底删除照片
     * @param id 照片ID
     * @return 删除结果
     */
    boolean permanentlyDeletePhoto(Integer id);

    /**
     * 获取回收站照片列表
     * @param page 分页参数
     * @return 分页结果
     */
    IPage<BlogPhoto> getTrashList(Page<BlogPhoto> page);

    /**
     * 清空回收站
     * @return 操作结果
     */
    boolean emptyTrash();

    /**
     * 批量删除照片（移至回收站）
     * @param ids 照片ID列表
     * @return 删除结果
     */
    boolean batchDeletePhotos(List<Integer> ids);

    /**
     * 统计照片总数
     */
    long count();
}