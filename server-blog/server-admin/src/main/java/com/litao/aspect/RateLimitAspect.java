package com.litao.aspect;

import com.litao.Result;
import com.litao.annotation.RateLimiter;
import com.litao.utils.IpUtils;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Configuration
@Slf4j
public class RateLimitAspect {

    @Autowired
    private RedisUtils redisUtils;

    @Around("execution(public * * (..)) && @annotation(com.litao.annotation.RateLimiter)")
    public Object interceptor(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);

        String key = buildKey(rateLimiter);
        long limit = rateLimiter.max();
        long time = rateLimiter.time();
        TimeUnit timeUnit = rateLimiter.timeUnit();

        // 仅捕获 Redis 限流异常，业务异常直接透传
        Long current;
        try {
            current = redisUtils.increment(key);
            if (current == 1) redisUtils.expire(key, time, timeUnit);
        } catch (Exception e) {
            log.warn("Redis 限流异常，降级放行: {}", e.getMessage());
            return joinPoint.proceed();
        }

        if (current > limit) {
            log.warn("请求被限流, key:{}, current:{}, limit:{}", key, current, limit);
            return Result.error(rateLimiter.message());
        }

        return joinPoint.proceed();
    }

    private String buildKey(RateLimiter rateLimiter) {
        StringBuilder sb = new StringBuilder();
        sb.append(rateLimiter.keyPrefix()).append(":");

        HttpServletRequest request = getRequest();
        if (request != null) {
            String ip = IpUtils.getClientIP(request);
            sb.append(ip).append(":");
        }

        sb.append(Thread.currentThread().getStackTrace()[3].getMethodName());

        return sb.toString();
    }

    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }
}