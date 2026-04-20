package com.litao.controller;

import com.litao.service.LikeThumbsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping("/like")
public class LikeThumbsController extends BaseWebController {
    
    @Autowired
    private LikeThumbsService likeThumbsService;
    
    /**
     * 点赞或取消点赞
     * @param type 点赞类型（1-文章，2-说说，3-留言，4-评论）
     * @param forId 目标ID
     * @param userId 用户ID（实际应从登录信息获取）
     * @param request HTTP请求
     * @return 点赞结果
     */
    @PostMapping("/toggle")
    public Map<String, Object> toggleLike(
            @RequestParam Integer type,
            @RequestParam Integer forId,
            @RequestParam Integer userId,
            HttpServletRequest request) {
        
        // 获取客户端IP地址
        String ip = getClientIp(request);
        
        return likeThumbsService.toggleLike(type, forId, userId, ip);
    }
    
    /**
     * 查询点赞状态
     * @param type 点赞类型
     * @param forId 目标ID
     * @param userId 用户ID
     * @return 点赞状态
     */
    @GetMapping("/status")
    public Map<String, Object> getLikeStatus(
            @RequestParam Integer type,
            @RequestParam Integer forId,
            @RequestParam(required = false) Integer userId) {
        
        Map<String, Object> result = new HashMap<>();
        boolean isLiked = likeThumbsService.isLiked(type, forId, userId);
        Integer likeCount = likeThumbsService.getLikeCount(type, forId);
        
        result.put("isLiked", isLiked);
        result.put("likeCount", likeCount);
        result.put("success", true);
        
        return result;
    }
    
    /**
     * 批量查询点赞状态（用于列表）
     * @param type 点赞类型
     * @param forIds 目标ID列表（逗号分隔）
     * @param userId 用户ID
     * @return 点赞状态列表
     */
    @GetMapping("/batchStatus")
    public Map<String, Object> batchGetLikeStatus(
            @RequestParam Integer type,
            @RequestParam String forIds,
            @RequestParam(required = false) Integer userId) {
        
        Map<String, Object> result = new HashMap<>();
        
        // 解析ID列表
        String[] idArray = forIds.split(",");
        Map<Integer, Map<String, Object>> statusMap = new HashMap<>();
        
        for (String idStr : idArray) {
            try {
                Integer forId = Integer.parseInt(idStr.trim());
                boolean isLiked = likeThumbsService.isLiked(type, forId, userId);
                Integer likeCount = likeThumbsService.getLikeCount(type, forId);
                
                Map<String, Object> itemStatus = new HashMap<>();
                itemStatus.put("isLiked", isLiked);
                itemStatus.put("likeCount", likeCount);
                
                statusMap.put(forId, itemStatus);
            } catch (NumberFormatException e) {
                // 跳过无效的ID
            }
        }
        
        result.put("statusMap", statusMap);
        result.put("success", true);
        
        return result;
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 处理多个IP的情况，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
}
