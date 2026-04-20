package com.litao.task;

import com.litao.service.VisitCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
/**
 * 访问统计定时任务
 * 职责：负责调度，定时触发数据持久化逻辑
 */
@Component
public class VisitCountSyncTask {
    @Autowired
    private VisitCountService visitCountService;
    /**
     * 每天凌晨 3 点执行
     * Cron 表达式: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void dailySync() {
        // 直接调用 Service 层的同步方法
        visitCountService.syncToDatabase();
    }
}
