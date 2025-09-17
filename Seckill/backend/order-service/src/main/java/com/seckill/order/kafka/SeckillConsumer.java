package com.seckill.order.kafka;

import com.seckill.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SeckillConsumer {
    
    private final OrderService orderService;
    
    @KafkaListener(topics = "seckill-events", groupId = "order-group")
    public void handleSeckillEvent(String message) {
        try {
            String[] parts = message.split(":");
            if (parts.length != 2) {
                log.error("Invalid seckill message format: {}", message);
                return;
            }
            
            Long userId = Long.parseLong(parts[0]);
            Long seckillId = Long.parseLong(parts[1]);
            
            log.info("Processing seckill event - userId: {}, seckillId: {}", userId, seckillId);
            
            boolean success = orderService.createSeckillOrder(userId, seckillId);
            
            if (success) {
                log.info("Seckill order created successfully - userId: {}, seckillId: {}", userId, seckillId);
            } else {
                log.warn("Failed to create seckill order - userId: {}, seckillId: {}", userId, seckillId);
            }
            
        } catch (Exception e) {
            log.error("Error processing seckill event: {}", message, e);
        }
    }
}