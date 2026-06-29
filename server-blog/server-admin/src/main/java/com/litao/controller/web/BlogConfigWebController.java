package com.litao.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.Result;
import com.litao.entity.BlogArticle;
import com.litao.entity.BlogConfig;
import com.litao.service.ArticleService;
import com.litao.service.BlogSiteManagementService;
import com.litao.service.VisitCountService;
import com.litao.utils.IpUtils;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/**
 * 用户端博客信息配置
 * */
@RestController
@Slf4j
public class BlogConfigWebController extends BaseWebController {
    @Autowired
    private BlogSiteManagementService blogSiteManagementService;

    @Autowired
    private ArticleService articleService;
    @Autowired
    private VisitCountService visitCountService;
    @Autowired
    private RedisUtils redisUtils;

    @GetMapping("/getBlogConfig")
    public Result getBlogConfig(){
        QueryWrapper<BlogConfig> wrapper=new QueryWrapper<>();
        BlogConfig blogConfig =blogSiteManagementService.getOne(wrapper);
        if(blogConfig!=null){
            return Result.sccuess("查询成功",blogConfig);
        }


        return Result.error("查询失败");
    }

    @GetMapping("/siteStats")
    public Result getSiteStats(HttpServletRequest request) {
        QueryWrapper<BlogArticle> articleWrapper = new QueryWrapper<>();
        articleWrapper.eq("status", 1);
        List<BlogArticle> articleList = articleService.list(articleWrapper);

        long articleCount = articleList.size();




        Long totalView = visitCountService.getVisitCount();

        long totalViewTimes = 0;
        if (totalView != null) {
            totalViewTimes = totalView;
        }

        // 3. 计算 "万" 单位
//        double visitCountW = Math.round((totalViewTimes / 10000.0) * 100.0) / 100.0;
        log.info("获取访问:{},{}",articleCount,totalViewTimes );
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("articleCount", articleCount);

        result.put("visitCountW", totalViewTimes);

        return Result.sccuess(result);
    }
    /**
     * 增加访问次数
     * */
    @PutMapping("/addViewCount")
    public Result addViewCount(HttpServletRequest request) {
        String clientIP = IpUtils.getClientIP(request);
        visitCountService.recordVisit(clientIP);
        return Result.sccuess("访问次数增加成功");
    }

}
