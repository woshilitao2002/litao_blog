package com.litao.service.impl;

import com.litao.config.RedisConfig;
import com.litao.constant.IpConstant;
import com.litao.mapper.BlogInfoMapper;
import com.litao.service.VisitCountService;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class VisitCountServiceImpl implements VisitCountService {
    @Autowired
    private BlogInfoMapper blogInfoMapper;
    @Autowired
    private RedisUtils redisUtils;
    // Redis Key 定义
    private static final String VISIT_COUNT_KEY = "blog:view_count:temp"; // 临时增量计数

    // 去重周期，例如 24 小时
    private static final long IP_VISIT_EXPIRE_SECONDS = 24 * 60 * 60;
    @Override
    public boolean recordVisit(String ip) {
        String ipKey= IpConstant.IP_KEY+ip;
        // 判断 IP 是否已访问过,如果以及访问返回true
       if(Boolean.TRUE.equals(redisUtils.exists(ipKey))){
           return false;
       }
        //记录ip,设置过期时间，实现去重
        redisUtils.setIfAbsentS(ipKey, "1", IP_VISIT_EXPIRE_SECONDS);
       redisUtils.increment(VISIT_COUNT_KEY);
       return true;
    }

    @Override
    public long getVisitCount() {
        // 1. 查数据库的基础值
        Long dbCount = blogInfoMapper.selectViewCount();
        if (dbCount == null) dbCount = 0L;
        // 2. 查 Redis 的今日增量
        Object count = redisUtils.getCacheObject(VISIT_COUNT_KEY);
        long l = count != null ? Long.parseLong(count.toString()) : 0;
        return l+dbCount;
    }

    /**
     * 数据同步逻辑 (由定时任务调用)
     * */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncToDatabase() {
    log.info("------ [定时任务] 开始执行凌晨3点访问数据同步 ------");
      try {
          // 1. 获取 Redis 中的增量值
          Object countObj = redisUtils.getCacheObject(VISIT_COUNT_KEY);
          if (countObj == null) {

              log.info("------ [定时任务] 今日无新访问记录，跳过同步。 ------");
              return;
          }
          long increment = Long.parseLong(countObj.toString());
          if (increment <= 0) {
              return;
          }
          // 2. 更新 MySQL
          int rows = blogInfoMapper.updateViewCount(increment);
          if (rows > 0) {
              // 3. 更新成功后，清空 Redis 计数器
              redisUtils.delete(VISIT_COUNT_KEY);
              log.info("------ [定时任务] 同步成功，本次新增: {} ------",increment);

          }
      }
      catch (Exception e)
      {
          e.printStackTrace();
          log.error("------ [定时任务] 同步失败 ------", e);
      }
    }
}
