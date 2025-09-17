package com.seckill.product.util;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Component
public class DistributedLockUtil {

    private final StringRedisTemplate redisTemplate;

    public DistributedLockUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "RedisTemplate must not be null");
    }

    /**
     * 尝试获取分布式锁
     * @param lockKey 锁的key
     * @param requestId 请求标识
     * @param expireTime 过期时间(秒)
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, String requestId, long expireTime) {
        if (lockKey == null || requestId == null) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(lockKey, requestId, expireTime, TimeUnit.SECONDS));
    }



    /**
     * 释放分布式锁
     * @param lockKey 锁的key
     * @param requestId 请求标识
     * @return 是否释放成功
     */
    public boolean releaseLock(String lockKey, String requestId) {
        String currentValue = redisTemplate.opsForValue().get(lockKey);
        if (currentValue != null && currentValue.equals(requestId)) {
            redisTemplate.delete(lockKey);
            return true;
        }
        return false;
    }

    /**
     * 获取锁的剩余时间
     * @param lockKey 锁的key
     * @return 剩余时间(秒)
     */
    public long getLockTime(String lockKey) {
        if (lockKey == null) {
            return -2L; // 与Redis的返回值一致，表示key不存在
        }
        Long expireTime = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
        return expireTime != null ? expireTime : -2L;
    }

    /**
     * 获取锁的持有者
     * @param lockKey 锁的key
     * @return 持有者标识
     */
    public String getLockOwner(String lockKey) {
        return redisTemplate.opsForValue().get(lockKey);
    }
}