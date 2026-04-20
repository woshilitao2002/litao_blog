package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.LikeThumbs;
import com.litao.mapper.LikeThumbsMapper;
import com.litao.service.LikeThumbsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 点赞服务实现类
 */
@Service
public class LikeThumbsServiceImpl extends ServiceImpl<LikeThumbsMapper, LikeThumbs> implements LikeThumbsService {
    
    @Autowired
    private LikeThumbsMapper likeThumbsMapper;
    
    /**
     * 点赞或取消点赞
     */
    @Override
    @Transactional
    public Map<String, Object> toggleLike(Integer type, Integer forId, Integer userId, String ip) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询是否已点赞
        LambdaQueryWrapper<LikeThumbs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LikeThumbs::getType, type)
                   .eq(LikeThumbs::getForId, forId)
                   .eq(LikeThumbs::getUserId, userId);
        
        LikeThumbs existingLike = likeThumbsMapper.selectOne(queryWrapper);
        
        boolean isLiked;
        if (existingLike != null) {
            // 已点赞，取消点赞
            likeThumbsMapper.deleteById(existingLike.getId());
            isLiked = false;
        } else {
            // 未点赞，添加点赞
            LikeThumbs like = new LikeThumbs();
            like.setType(type);
            like.setForId(forId);
            like.setUserId(userId);
            like.setIp(ip);
            like.setCreatedAt(LocalDateTime.now());
            like.setUpdatedAt(LocalDateTime.now());
            
            likeThumbsMapper.insert(like);
            isLiked = true;
        }
        
        // 获取最新点赞数量
        Integer likeCount = getLikeCount(type, forId);
        
        result.put("isLiked", isLiked);
        result.put("likeCount", likeCount);
        result.put("success", true);
        
        return result;
    }
    
    /**
     * 查询点赞状态
     */
    @Override
    public boolean isLiked(Integer type, Integer forId, Integer userId) {
        if (userId == null) {
            return false;
        }
        
        LambdaQueryWrapper<LikeThumbs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LikeThumbs::getType, type)
                   .eq(LikeThumbs::getForId, forId)
                   .eq(LikeThumbs::getUserId, userId);
        
        return likeThumbsMapper.selectCount(queryWrapper) > 0;
    }
    
    /**
     * 获取点赞数量
     */
    @Override
    public Integer getLikeCount(Integer type, Integer forId) {
        LambdaQueryWrapper<LikeThumbs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LikeThumbs::getType, type)
                   .eq(LikeThumbs::getForId, forId);
        
        return Math.toIntExact(likeThumbsMapper.selectCount(queryWrapper));
    }
}
