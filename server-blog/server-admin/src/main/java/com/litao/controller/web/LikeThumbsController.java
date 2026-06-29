package com.litao.controller.web;


import com.litao.Result;
import com.litao.service.LikeThumbsService;
import com.litao.utils.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping("/web/like")
@Slf4j
public class LikeThumbsController{

    @Autowired
    private LikeThumbsService likeThumbsService;

    /**
     * 点赞或取消点赞
     * @param params 包含 type(类型), forId(目标ID), userId(用户ID)
     * @param request HTTP请求
     * @return 点赞结果
     */
    @PostMapping("/toggle")
    public Result toggleLike(@RequestBody Map<String, Integer> params,
            HttpServletRequest request) {

        Integer type = params.get("type");
        Integer forId = params.get("forId");
        Integer userId = params.get("userId");

        // 获取客户端IP地址
        String ip = IpUtils.getClientIP(request);

        Map<String, Object> result = likeThumbsService.toggleLike(type, forId, userId, ip);
        return Result.sccuess(result);
    }

    /**
     * 查询点赞状态
     * @param type 点赞类型
     * @param forId 目标ID
     * @param userId 用户ID
     * @return 点赞状态
     */
    @GetMapping("/status")
    public Result getLikeStatus(
            @RequestParam Integer type,
            @RequestParam Integer forId,
            @RequestParam(required = false) Integer userId) {

        Map<String, Object> result = new HashMap<>();
        boolean isLiked = likeThumbsService.isLiked(type, forId, userId);
        Integer likeCount = likeThumbsService.getLikeCount(type, forId);

        result.put("isLiked", isLiked);
        result.put("likeCount", likeCount);

        return Result.sccuess(result);
    }

    /**
     * 批量查询点赞状态（用于列表）
     * @param type 点赞类型
     * @param forIds 目标ID列表（逗号分隔）
     * @param userId 用户ID
     * @return 点赞状态列表
     */
    @GetMapping("/batchStatus")
    public Result batchGetLikeStatus(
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

        return Result.sccuess(result);
    }


}
