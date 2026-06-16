package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.entity.LikeThumbs;
import java.util.Map;

/**
 * 点赞服务接口
 */
public interface LikeThumbsService extends IService<LikeThumbs> {
    
    /**
     * 点赞或取消点赞
     * @param type 点赞类型（1-文章，2-说说，3-留言，4-评论）
     * @param forId 目标ID
     * @param userId 用户ID
     * @param ip IP地址
     * @return 操作结果
     */
    Map<String, Object> toggleLike(Integer type, Integer forId, Integer userId, String ip);
    
    /**
     * 查询点赞状态
     * @param type 点赞类型
     * @param forId 目标ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean isLiked(Integer type, Integer forId, Integer userId);
    
    /**
     * 获取点赞数量
     * @param type 点赞类型
     * @param forId 目标ID
     * @return 点赞数量
     */
    Integer getLikeCount(Integer type, Integer forId);
}
