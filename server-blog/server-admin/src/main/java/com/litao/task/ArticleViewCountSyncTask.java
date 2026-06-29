package com.litao.task;

import com.litao.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 文章访问量同步定时任务
 * 职责：负责调度，定时触发文章访问量数据持久化逻辑
 */
@Component
public class ArticleViewCountSyncTask {

    @Autowired
    private ArticleService articleService;

    /**
     * 每5分钟执行一次，将Redis中的访问量增量同步到MySQL
     * Cron 表达式: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void syncArticleViewCounts() {
        // 直接调用 Service 层的同步方法
        articleService.syncArticleViewCounts();
    }
}
