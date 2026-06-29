package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.BlogTalkPhoto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 说说图片Mapper
 */
@Mapper
public interface BlogTalkPhotoMapper extends BaseMapper<BlogTalkPhoto> {
    
    /**
     * 批量插入说说图片
     * @param photoList 图片列表
     * @return 插入数量
     */
    int insertBatch(@Param("photoList") List<BlogTalkPhoto> photoList);
}