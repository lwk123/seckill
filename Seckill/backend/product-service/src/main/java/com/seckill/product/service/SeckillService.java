package com.seckill.product.service;

import com.seckill.product.entity.SeckillProduct;

public interface SeckillService {
    /**
     * Process seckill request
     * @param seckillId seckill product ID
     * @param userId user ID
     * @return seckill result
     */
    SeckillProduct processSeckill(Long seckillId, Long userId);
}