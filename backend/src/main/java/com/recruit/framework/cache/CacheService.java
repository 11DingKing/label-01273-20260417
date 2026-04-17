package com.recruit.framework.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务
 * 
 * 功能：
 * 1. 基础缓存操作（get/set/delete）
 * 2. 过期时间管理
 * 3. 批量操作
 * 4. 分布式锁
 * 5. 计数器
 * 
 * 缓存策略：
 * - 热点数据缓存（职位列表、统计数据）
 * - Token 缓存
 * - 验证码缓存
 * - 接口限流
 * 
 * @author recruit-system
 * @since 1.0.0
 */
@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // ==================== 缓存 Key 前缀 ====================
    
    /** 登录用户 Token */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";
    
    /** 验证码 */
    public static final String CAPTCHA_KEY = "captcha:";
    
    /** 职位详情缓存 */
    public static final String POSITION_KEY = "position:";
    
    /** 职位列表缓存 */
    public static final String POSITION_LIST_KEY = "position_list:";
    
    /** 统计数据缓存 */
    public static final String STATISTICS_KEY = "statistics:";
    
    /** 接口限流 */
    public static final String RATE_LIMIT_KEY = "rate_limit:";
    
    /** 分布式锁 */
    public static final String LOCK_KEY = "lock:";

    // ==================== 基础操作 ====================

    /**
     * 设置缓存（无过期时间）
     */
    public <T> void set(String key, T value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("设置缓存失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 设置缓存（带过期时间）
     */
    public <T> void set(String key, T value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.error("设置缓存失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        try {
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();
            return (T) ops.get(key);
        } catch (Exception e) {
            log.error("获取缓存失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public boolean delete(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception e) {
            log.error("删除缓存失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 批量删除缓存
     */
    public long delete(Collection<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("批量删除缓存失败: error={}", e.getMessage());
            return 0;
        }
    }

    /**
     * 判断 key 是否存在
     */
    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("判断缓存是否存在失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 设置过期时间
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
        } catch (Exception e) {
            log.error("设置过期时间失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 获取过期时间
     */
    public long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.error("获取过期时间失败: key={}, error={}", key, e.getMessage());
            return -1;
        }
    }

    // ==================== 计数器操作 ====================

    /**
     * 递增
     */
    public long increment(String key) {
        return increment(key, 1);
    }

    /**
     * 递增指定值
     */
    public long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("递增失败: key={}, error={}", key, e.getMessage());
            return 0;
        }
    }

    /**
     * 递减
     */
    public long decrement(String key) {
        return decrement(key, 1);
    }

    /**
     * 递减指定值
     */
    public long decrement(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("递减失败: key={}, error={}", key, e.getMessage());
            return 0;
        }
    }

    // ==================== 分布式锁 ====================

    /**
     * 尝试获取分布式锁
     *
     * @param lockKey    锁的 key
     * @param requestId  请求标识（用于释放锁时验证）
     * @param expireTime 过期时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, String requestId, long expireTime) {
        try {
            String key = LOCK_KEY + lockKey;
            Boolean result = redisTemplate.opsForValue()
                    .setIfAbsent(key, requestId, expireTime, TimeUnit.SECONDS);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("获取分布式锁失败: lockKey={}, error={}", lockKey, e.getMessage());
            return false;
        }
    }

    /**
     * 释放分布式锁
     *
     * @param lockKey   锁的 key
     * @param requestId 请求标识
     * @return 是否释放成功
     */
    public boolean unlock(String lockKey, String requestId) {
        try {
            String key = LOCK_KEY + lockKey;
            Object value = redisTemplate.opsForValue().get(key);
            if (requestId.equals(value)) {
                return delete(key);
            }
            return false;
        } catch (Exception e) {
            log.error("释放分布式锁失败: lockKey={}, error={}", lockKey, e.getMessage());
            return false;
        }
    }

    // ==================== 接口限流 ====================

    /**
     * 检查接口调用频率
     *
     * @param key       限流 key（通常为 接口路径:用户ID 或 接口路径:IP）
     * @param maxCount  时间窗口内最大调用次数
     * @param windowSec 时间窗口（秒）
     * @return 是否允许调用
     */
    public boolean checkRateLimit(String key, int maxCount, int windowSec) {
        try {
            String rateLimitKey = RATE_LIMIT_KEY + key;
            Long count = redisTemplate.opsForValue().increment(rateLimitKey);
            
            if (count != null && count == 1) {
                // 第一次调用，设置过期时间
                redisTemplate.expire(rateLimitKey, windowSec, TimeUnit.SECONDS);
            }
            
            return count == null || count <= maxCount;
        } catch (Exception e) {
            log.error("限流检查失败: key={}, error={}", key, e.getMessage());
            // 出错时默认允许通过，避免影响正常业务
            return true;
        }
    }

    // ==================== 业务缓存方法 ====================

    /**
     * 缓存职位详情
     */
    public void cachePosition(Long positionId, Object position) {
        set(POSITION_KEY + positionId, position, 1, TimeUnit.HOURS);
    }

    /**
     * 获取职位详情缓存
     */
    public <T> T getPositionCache(Long positionId) {
        return get(POSITION_KEY + positionId);
    }

    /**
     * 删除职位缓存
     */
    public void deletePositionCache(Long positionId) {
        delete(POSITION_KEY + positionId);
        // 同时清除列表缓存
        deleteByPattern(POSITION_LIST_KEY + "*");
    }

    /**
     * 缓存统计数据
     */
    public void cacheStatistics(String type, Object data) {
        set(STATISTICS_KEY + type, data, 5, TimeUnit.MINUTES);
    }

    /**
     * 获取统计数据缓存
     */
    public <T> T getStatisticsCache(String type) {
        return get(STATISTICS_KEY + type);
    }

    /**
     * 按模式删除缓存
     */
    public void deleteByPattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("按模式删除缓存: pattern={}, count={}", pattern, keys.size());
            }
        } catch (Exception e) {
            log.error("按模式删除缓存失败: pattern={}, error={}", pattern, e.getMessage());
        }
    }
}
