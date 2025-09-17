package com.seckill.product.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SeckillOrder {
    private Long id;
    private Long userId;
    private Long seckillId;
    private Long orderId;
    private Integer status = 1; // 1:秒杀成功 2:已支付 3:已取消
    private LocalDateTime createTime;
}