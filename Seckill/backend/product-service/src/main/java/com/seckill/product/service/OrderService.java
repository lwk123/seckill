package com.seckill.product.service;

import com.seckill.product.entity.SeckillOrder;

public interface OrderService {
    /**
     * 处理秒杀订单
     * @param seckillOrder 秒杀订单
     * @return 处理结果
     */
    boolean processSeckillOrder(SeckillOrder seckillOrder);

    /**
     * 处理失败的秒杀订单
     * @param seckillOrder 秒杀订单
     */
    void handleFailedSeckillOrder(SeckillOrder seckillOrder);
}