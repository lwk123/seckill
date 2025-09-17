package com.seckill.product.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.seckill.product.entity.SeckillOrder;
import com.seckill.product.service.OrderService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SeckillConsumer {

    private static final Logger logger = LoggerFactory.getLogger(SeckillConsumer.class);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderService orderService;

    @KafkaListener(topics = "${seckill.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeSeckillMessage(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            SeckillOrder seckillOrder = objectMapper.readValue(record.value(), SeckillOrder.class);
            
            // 处理秒杀订单
            boolean success = orderService.processSeckillOrder(seckillOrder);
            
            if (success) {
                logger.info("成功处理秒杀订单: {}", seckillOrder);
                ack.acknowledge();
            } else {
                logger.error("处理秒杀订单失败: {}", seckillOrder);
                // 失败时不确认消息，等待重试
            }
        } catch (IOException e) {
            logger.error("解析秒杀消息失败: {}", record.value(), e);
            ack.acknowledge(); // 解析失败的消息直接丢弃
        } catch (Exception e) {
            logger.error("处理秒杀消息异常: {}", record.value(), e);
            // 其他异常不确认消息，等待重试
        }
    }

    @KafkaListener(topics = "${seckill.kafka.dead-letter-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeDeadLetterMessage(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            SeckillOrder seckillOrder = objectMapper.readValue(record.value(), SeckillOrder.class);
            logger.warn("收到死信队列消息: {}", seckillOrder);
            
            // 记录失败订单或发送告警
            orderService.handleFailedSeckillOrder(seckillOrder);
            
            ack.acknowledge();
        } catch (Exception e) {
            logger.error("处理死信队列消息异常: {}", record.value(), e);
            ack.acknowledge(); // 死信队列消息处理失败也确认，避免无限循环
        }
    }
}