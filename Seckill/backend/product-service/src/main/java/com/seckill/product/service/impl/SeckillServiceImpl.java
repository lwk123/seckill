package com.seckill.product.service.impl;

import com.seckill.product.entity.SeckillProduct;
import com.seckill.product.repository.SeckillProductRepository;
import com.seckill.product.service.SeckillService;
import com.seckill.product.util.DistributedLockUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
public class SeckillServiceImpl implements SeckillService {

    @Autowired
    private SeckillProductRepository seckillProductRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    @Value("${seckill.redis.stock-key-prefix}")
    private String stockKeyPrefix;

    @Value("${seckill.redis.result-key-prefix}")
    private String resultKeyPrefix;

    @Value("${seckill.redis.lock-timeout-seconds}")
    private int lockTimeoutSeconds;

    @Override
    @Transactional
    public SeckillProduct processSeckill(Long seckillId, Long userId) {
        String stockKey = stockKeyPrefix + seckillId;
        String resultKey = resultKeyPrefix + seckillId;
        String lockKey = "seckill:stock:" + seckillId;
        String requestId = "seckill-" + System.currentTimeMillis();

        try {
            // 获取库存锁，防止超卖
            if (!distributedLockUtil.tryLock(lockKey, requestId, lockTimeoutSeconds)) {
                return null;
            }

            // 检查库存
            Long stock = redisTemplate.opsForValue().decrement(stockKey);
            if (stock == null || stock < 0) {
                // 库存不足，恢复库存
                redisTemplate.opsForValue().increment(stockKey);
                return null;
            }

            // 创建订单
            SeckillProduct seckillProduct = seckillProductRepository.findById(seckillId);
            if (seckillProduct == null || seckillProduct.getStockCount() <= 0) {
                // 库存不足，恢复库存
                redisTemplate.opsForValue().increment(stockKey);
                return null;
            }

            // 扣减库存
            seckillProduct.setStockCount(seckillProduct.getStockCount() - 1);
            seckillProductRepository.save(seckillProduct);

            // 记录秒杀结果
            redisTemplate.opsForHash().put(resultKey, "user:" + userId, "success");

            return seckillProduct;
        } finally {
            distributedLockUtil.releaseLock(lockKey, requestId);
        }
    }
}