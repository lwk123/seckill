package com.seckill.order.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private Long productId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal orderPrice;
    
    @Column(nullable = false)
    private Integer quantity = 1;
    
    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1; // 1:待支付 2:已支付 3:已取消 4:已完成
    
    @Column(updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime payTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}