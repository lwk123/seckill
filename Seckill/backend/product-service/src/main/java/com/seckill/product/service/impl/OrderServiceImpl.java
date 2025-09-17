package com.seckill.product.service.impl;

import com.seckill.product.entity.SeckillOrder;
import com.seckill.product.mapper.SeckillOrderMapper;
import com.seckill.product.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${seckill.kafka.dead-letter-topic}")
    private String deadLetterTopic;

    @Override
    @Transactional
    public boolean processSeckillOrder(SeckillOrder seckillOrder) {
        try {
            // 保存秒杀订单
            seckillOrderMapper.save(seckillOrder);
            
            // 这里可以添加其他业务逻辑，如发送通知等
            
            return true;
        } catch (Exception e) {
            // 处理失败，发送到死信队列
            sendToDeadLetterQueue(seckillOrder);
            return false;
        }
    }

    @Override
    public void handleFailedSeckillOrder(SeckillOrder seckillOrder) {
        // 记录失败订单日志
        // 这里可以添加告警逻辑，如发送邮件或短信通知管理员
        
        // 可以尝试补偿处理
        try {
            seckillOrderMapper.save(seckillOrder);
        } catch (Exception e) {
            // 补偿失败，记录日志
        }
    }

    private void sendToDeadLetterQueue(SeckillOrder seckillOrder) {
        try {
            kafkaTemplate.send(deadLetterTopic, seckillOrder.toString());
        } catch (Exception e) {
            // 发送死信队列失败，记录日志
        }
    }
}