package com.litao.listener;

import com.litao.constant.RabbitMqConstant;
import com.litao.constant.RedisConstant;
import com.litao.mapper.ArticleMapper;
import com.litao.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ArticleViewListener {
     private final ArticleMapper articleMapper;
     private final RedisUtils redisUtils;

     private static final int SYNC_THRESHOLD = 100;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = RabbitMqConstant.QUEUE_NAME, durable = "true"),
            exchange = @Exchange(value = RabbitMqConstant.EXCHANGE_NAME, type = ExchangeTypes.DIRECT),
            key = RabbitMqConstant.ROUTING_KEY
    ))
    public void updateViewCount(String message) {
        try {
            String[] parts = message.split(":");
            if (parts.length != 2) {
                log.warn("消息格式错误: {}", message);
                return;
            }

            Integer articleId = Integer.parseInt(parts[0]);
            String clientIP = parts[1];

            processArticleView(articleId, clientIP);

            log.debug("文章访问记录处理成功，文章ID: {}, IP: {}", articleId, clientIP);
        } catch (Exception e) {
            log.error("处理文章访问消息失败，消息内容: {}", message, e);
        }
    }

    private void processArticleView(Integer articleId, String clientIP) {
        String ipKey = RedisConstant.IP_KEY_ARTICLE + articleId + ":" + clientIP;
        String viewKey = RedisConstant.IP_KEY_ARTICLE_VIEW + articleId;
        String hllKey = RedisConstant.ARTICLE_UV_HLL + articleId;
        String changedSetKey = RedisConstant.ARTICLE_VIEW_CHANGED_SET;

        long currentTime = System.currentTimeMillis() / 1000;

        Object existingTime = redisUtils.getCacheObject(ipKey);
        if (existingTime != null) {
            long lastTime = Long.parseLong(existingTime.toString());
            if (currentTime - lastTime < 60) {
                log.debug("IP {} 在1分钟内已访问过文章 {}，跳过计数", clientIP, articleId);
                return;
            }
        }

        redisUtils.setCacheObject(ipKey, currentTime, 5L, java.util.concurrent.TimeUnit.MINUTES);

        redisUtils.addUV(hllKey, clientIP);

        Long currentCount = redisUtils.increment(viewKey);

        redisUtils.expire(viewKey, 24, java.util.concurrent.TimeUnit.HOURS);

        redisUtils.addToSet(changedSetKey, String.valueOf(articleId));

        if (currentCount != null && currentCount >= SYNC_THRESHOLD) {
            log.info("文章 {} 访问量达到阈值({})，触发即时同步", articleId, SYNC_THRESHOLD);
            triggerImmediateSync(articleId, viewKey, changedSetKey);
        }
    }

    private void triggerImmediateSync(Integer articleId, String viewKey, String changedSetKey) {
        try {
            Object countObj = redisUtils.getCacheObject(viewKey);
            if (countObj == null) {
                return;
            }

            long increment = Long.parseLong(countObj.toString());
            if (increment <= 0) {
                return;
            }

            int rows = articleMapper.updateViewCount(articleId, increment);
            if (rows > 0) {
                redisUtils.delete(viewKey);
                redisUtils.removeFromSet(changedSetKey, String.valueOf(articleId));
                log.info("即时同步成功，文章 {}，增量: {}", articleId, increment);
            }
        } catch (Exception e) {
            log.error("即时同步失败，文章 {}", articleId, e);
        }
    }
}
