package com.litao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 异步线程池配置
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * SSE 消息推送专用线程池
     * 核心线程2，最大5，队列100，避免消息推送阻塞主业务
     */
    @Bean("sseExecutor")
    Executor sseExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("sse-");
        executor.setRejectedExecutionHandler((r, exec) -> {
            // 队列满时由调用线程执行（降级为同步）
            r.run();
        });
        executor.initialize();
        return executor;
    }
}
