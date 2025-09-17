package com.seckill.product.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SeckillProduct {
    private Long id;
    private Long productId;
    private BigDecimal seckillPrice;
    private Integer stockCount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 添加缺失的方法
    public Long getId() {
        return this.id;
    }

    public LocalDateTime getStartTime() {
        return this.startDate;
    }

    public LocalDateTime getEndTime() {
        return this.endDate;
    }

    public Long getProductId() {
        return this.productId;
    }

    public BigDecimal getSeckillPrice() {
        return this.seckillPrice;
    }

    public Integer getStockCount() {
        return this.stockCount;
    }

    public void setStockCount(Integer stockCount) {
        this.stockCount = stockCount;
    }

    public Long getOrderId() {
        return this.id;
    }
}