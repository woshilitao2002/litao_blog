package com.litao.interceptor;

import com.litao.utils.IpUtils;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class VisitStatsInterceptor implements HandlerInterceptor {
    @Autowired
    private RedisUtils redisUtil;
    // Redis Key 前缀
    private static final String TOTAL_VIEW_KEY = "site:stats:total_views";
    private static final String IP_RECORD_PREFIX = "visit:ip:record:";
    // 日期格式
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 只拦截 Controller 方法，放过静态资源
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String requestURI = request.getRequestURI();

        // 2. 【关键】只处理 /web 开头的请求
        if (!requestURI.startsWith("/web")) {
            return true;
        }

        // 3. 【可选】排除统计接口本身，防止调用统计接口时自己也增加了一次访问量
        // 根据你的实际路径调整，例如 /web/siteStats
        if (requestURI.contains("/siteStats")) {
            return true;
        }

        // 4. 获取用户真实 IP
        String ip = IpUtils.getClientIP(request);
        if (ip == null || ip.isEmpty()) {
            return true; // 获取不到IP则不统计
        }

        // 5. 构建去重 Key: visit:ip:record:2026-03-25:192.168.1.1:/web/article/1
        // 为了简化，我们可以按 "天 + IP + 路径" 来去重，或者简单点 "天 + IP" (如果只想统计独立访客UV)
        // 这里采用：天 + IP + 路径 (更精确，防止同一个人刷不同文章)
        // 如果你只想统计全站独立IP，Key 可以是：visit:ip:day:2026-03-25:192.168.1.1
        String today = LocalDate.now().format(DATE_FORMAT);

        // 方案 A: 统计全站独立访客 (推荐用于首页/全站统计)
        // 同一个IP一天内无论访问多少个页面，全站总数只加1
        String uniqueIpKey = IP_RECORD_PREFIX + today + ":" + ip;

        // 方案 B: 统计具体页面热度 (如果需要单独统计某篇文章)
        // 提取文章ID逻辑较复杂，这里先演示全站统计 + 简单路径统计
        // 如果需求是“每个文章独立计数”，建议在获取到文章ID后（如路径中有/{id}）再单独处理

        // 6. 尝试设置 Key (SETNX)，如果返回 true 说明是今天第一次访问
        // 设置过期时间为 25 小时，防止时间临界点问题，也节省内存

        Boolean isNewVisit = redisUtil.setIfAbsent(uniqueIpKey, "1", 25);
        if (Boolean.TRUE.equals(isNewVisit)) {
            // 是新访客，执行计数

            // 6.1 增加全站总访问量
            redisUtil.increment(TOTAL_VIEW_KEY);

            log.info("新增访问 - IP: {}, 路径: {}, 当前总站次: {}", ip, requestURI, redisUtil.get(TOTAL_VIEW_KEY));

            // 6.2 (进阶) 如果需要单独统计某篇文章的访问量
            // 可以在这里解析 requestURI 获取文章 ID，然后 redisUtil.increment("article:views:" + articleId);
            // 例如: /web/article/100 -> 提取 100
            // extractAndCountArticle(requestURI);
        }

        // 放行，继续执行后续操作
        return true;
    }
}
