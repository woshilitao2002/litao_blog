package com.litao.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {
    @Autowired
    public RedisTemplate redisTemplate;


    public void setForValue(String verifyCodeKey,String verifyCode,int expireTime,TimeUnit timeUnit){
        redisTemplate.opsForValue().set(verifyCodeKey, verifyCode, expireTime, timeUnit);
    }
    public Object getCacheObject(final String key)
    {
        ValueOperations valueOperations = redisTemplate.opsForValue();

        return valueOperations.get(key);
    }
    //小时
    public Boolean setIfAbsent(String key, String value, long timeoutHours) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeoutHours, TimeUnit.HOURS);
    }
    //秒
    public Boolean setIfAbsentS(String key, String value, long timeoutSeconds) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }


    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    public String get(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? value.toString() : null;
    }
    //判断key是否存在
    public Boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }
    //清除
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
