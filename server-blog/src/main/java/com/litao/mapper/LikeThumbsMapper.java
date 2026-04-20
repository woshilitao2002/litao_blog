package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.LikeThumbs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 点赞表Mapper接口
 */
@Mapper
public interface LikeThumbsMapper extends BaseMapper<LikeThumbs> {
    
    /**
     * 查询用户是否已点赞
     * @param type 点赞类型
     * @param forId 目标ID
     * @param userId 用户ID
     * @return 点赞记录
     */
    LikeThumbs selectByUserAndTarget(@Param("type") Integer type, 
                                     @Param("forId") Integer forId, 
                                     @Param("userId") Integer userId);
    
    /**
     * 统计某目标的点赞数量
     * @param type 点赞类型
     * @param forId 目标ID
     * @return 点赞数量
     */
    Integer countByTarget(@Param("type") Integer type, 
                          @Param("forId") Integer forId);
}
