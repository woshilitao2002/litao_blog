package com.litao.constant;

public class RedisConstant {
    public static final String IP_KEY = "addView:ip";
    public static final String IP_KEY_ARTICLE="addView:article:";
    public static final String IP_KEY_ARTICLE_VIEW="addView:article:view:";

    // HyperLogLog统计UV相关
    public static final String ARTICLE_UV_HLL = "article:uv:hll:";
    public static final String ARTICLE_PV_COUNT = "article:pv:count:"; // PV 计数键前缀
    public static final String ARTICLE_VIEW_CHANGED_SET = "article:view:changed:set"; // 待同步的文章ID集合
    // 文章详情缓存
    public static final String ARTICLE_DETAIL_CACHE = "article:detail:";
    // 文章详情缓存空对象标记
    public static final String ARTICLE_DETAIL_NULL = "article:detail:null:";
    // 文章详情缓存互斥锁
    public static final String ARTICLE_DETAIL_LOCK = "article:detail:lock:";
    
    // 前台文章列表缓存
    public static final String ARTICLE_LIST_CACHE = "article:list:";
    // 文章时间轴缓存
    public static final String ARTICLE_ARCHIVES_CACHE = "article:archives:";
    
    // 缓存过期时间配置（分钟）
    public static final long CACHE_EXPIRE_MINUTES = 30;              // 基础缓存过期时间：30分钟
    public static final long RANDOM_EXPIRE_MINUTES = 10;             // 随机时间范围：1-10分钟（防止雪崩）
    public static final long NULL_CACHE_EXPIRE_MINUTES = 5;          // 空对象缓存基础时间：5分钟
    // Redis中存储离线消息的Key前缀,私聊离线消息
    public static final String OFFLINE_MESSAGE_KEY_PREFIX = "offline_msg:user:";
    //群发/广播离线消息
    public static final String GLOBAL_BROADCAST_QUEUE = "offline_msg:global";
    // 全局广播消息已读标记 (Set): key = global_msg_read:{userId}, member = msgId
    public static final String GLOBAL_MSG_READ_PREFIX = "global_msg_read:";

    // 互斥锁配置
    public static final long LOCK_EXPIRE_SECONDS = 10;               // 互斥锁过期时间：10秒（防止死锁）
    //redisson 配置
    public static final String REDISSON_KEY_ARTICLE = "lock:article:category:";
}
