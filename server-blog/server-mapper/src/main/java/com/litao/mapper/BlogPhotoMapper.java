package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.BlogPhoto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 照片Mapper接口
 */
@Mapper
public interface BlogPhotoMapper extends BaseMapper<BlogPhoto> {
    
    /**
     * 根据相册ID删除照片
     * @param albumId 相册ID
     * @return 删除数量
     */
    int deleteByAlbumId(@Param("albumId") Integer albumId);
    
    /**
     * 根据相册ID更新状态
     * @param albumId 相册ID
     * @param status 状态
     * @return 更新数量
     */
    int updateStatusByAlbumId(@Param("albumId") Integer albumId, @Param("status") Integer status);
    
    /**
     * 批量查询相册下的照片数量
     * @param albumIds 相册ID列表
     * @return 相册ID和照片数量的映射列表
     */
    List<Map<String, Object>> countByAlbumIds(@Param("albumIds") List<Integer> albumIds);
    
    /**
     * 批量插入照片
     * @param photoList 照片列表
     * @return 插入数量
     */
    int insertBatch(@Param("photoList") List<BlogPhoto> photoList);
}