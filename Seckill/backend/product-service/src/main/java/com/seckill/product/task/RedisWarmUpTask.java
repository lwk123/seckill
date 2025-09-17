package com.seckill.product.task;

import com.seckill.product.entity.SeckillProduct;
import com.seckill.product.mapper.SeckillProductMapper;
import com.seckill.product.util.DistributedLockUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.time.ZoneOffset;
import java.time.LocalDateTime;

@Component
public class RedisWarmUpTask {

    @Autowired
    private SeckillProductMapper seckillProductMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    @Value("${seckill.redis.stock-key-prefix}")
    private String stockKeyPrefix;

    @Value("${seckill.redis.result-key-prefix}")
    private String resultKeyPrefix;

    @Value("${seckill.redis.stock-warmup-seconds}")
    private int stockWarmupSeconds;

    /**
     * 每天凌晨1点执行，预热即将开始的秒杀商品库存
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void warmUpSeckillStock() {
        // 获取即将开始的秒杀商品列表
        List<SeckillProduct> upcomingProducts = seckillProductMapper.selectUpcomingSeckillProducts(stockWarmupSeconds);
        
        for (SeckillProduct product : upcomingProducts) {
            String lockKey = "warmup:lock:" + product.getId();
            String requestId = "warmup-" + System.currentTimeMillis();
            
            try {
                // 获取分布式锁，防止重复预热
                if (distributedLockUtil.tryLock(lockKey, requestId, 60)) {
                    String stockKey = stockKeyPrefix + product.getId();
                    String resultKey = resultKeyPrefix + product.getId();
                    
                    // 设置库存
                    redisTemplate.opsForValue().set(stockKey, String.valueOf(product.getStockCount()));
                    
                    // 设置过期时间为秒杀结束时间
                    long expireTime = (product.getEndTime().toEpochSecond(ZoneOffset.of("+8")) * 1000 - System.currentTimeMillis()) / 1000;
                    redisTemplate.expire(stockKey, expireTime, TimeUnit.SECONDS);
                    
                    // 初始化秒杀结果
                    redisTemplate.opsForHash().put(resultKey, "productId", String.valueOf(product.getProductId()));
                    redisTemplate.opsForHash().put(resultKey, "seckillId", String.valueOf(product.getId()));
                    redisTemplate.opsForHash().put(resultKey, "seckillPrice", String.valueOf(product.getSeckillPrice()));
                    redisTemplate.expire(resultKey, expireTime, TimeUnit.SECONDS);
                }
            } finally {
                // 释放锁
                distributedLockUtil.releaseLock(lockKey, requestId);
            }
        }
    }
}