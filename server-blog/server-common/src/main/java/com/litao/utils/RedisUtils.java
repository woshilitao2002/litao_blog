package com.litao.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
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

        return redisTemplate.opsForValue().get(key);
    }
    //小时
    public Boolean setIfAbsent(String key, String value, long timeoutHours) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeoutHours, TimeUnit.HOURS);
    }
    //秒
    public Boolean setIfAbsentS(String key, String value, long timeoutSeconds) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeoutSeconds, TimeUnit.SECONDS);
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

    // 添加元素到Set
    public Long addToSet(String key, String value) {
        return redisTemplate.opsForSet().add(key, value);
    }
    /**
     * 使用 HyperLogLog 统计 UV（独立访客数）
     * @param key Redis键名
     * @param userIp 用户IP
     * @return 添加成功的数量
     */
    public Long addUV(String key, String userIp) {
        return redisTemplate.opsForHyperLogLog().add(key, userIp);
    }
    /**
     * 获取 HyperLogLog 的 UV 估算值
     * @param key Redis键名
     * @return UV 数量
     */
    public Long getUV(String key) {
        return redisTemplate.opsForHyperLogLog().size(key);
    }
    /**
     * 原子自增，用于统计 PV（页面访问量）
     * @param key Redis键名
     * @return 自增后的值
     */
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }
    // 获取Set中的所有元素
    public Set<Object> getSetMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }
    //设置过期时间
    public void expire(String key, long timeout, TimeUnit timeUnit) {
        redisTemplate.expire(key, timeout, timeUnit);
    }
    // 判断元素是否在Set中
    public Boolean isMemberOfSet(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }

    // 删除Set中的元素
    public Long removeFromSet(String key, Object value) {
        return redisTemplate.opsForSet().remove(key, value);
    }

    // 设置缓存对象
    public void setCacheObject(final String key, final Object value, final Long timeout, final TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    // 设置缓存对象（不设置过期时间）
    public void setCacheObject(final String key, final Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    // 尝试获取分布式锁
    public Boolean tryLock(String key, String value, long timeoutSeconds) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }

    // 释放分布式锁
    public Boolean releaseLock(String key, String value) {
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        try {
            Long result = (Long) redisTemplate.execute(
                    new org.springframework.data.redis.core.script.DefaultRedisScript<>(script, Long.class),
                    java.util.Collections.singletonList(key),
                    value
            );
            return result != null && result > 0;
        } catch (Exception e) {
            return false;
        }
    }
    //添加列表
    public void addListData(String key,String data)
    {
        redisTemplate.opsForList().leftPush(key,data);
    }
    //获取列所有元素
    public List<Object> redisListData(String key)
    {
        return redisTemplate.opsForList().range(key,0,-1);
    }

    //获取字符串列表
    public List<String> redisStringListData(String key)
    {
        List<Object> list = redisTemplate.opsForList().range(key,0,-1);
        if (list == null) {
            return null;
        }
        List<String> result = new java.util.ArrayList<>();
        for (Object obj : list) {
            if (obj != null) {
                result.add(obj.toString());
            }
        }
        return result;
    }
    // 获取匹配的 key 集合
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    //删除
    public Boolean deleteRedisList(String key)
    {
        return redisTemplate.delete(key);
    }

}
