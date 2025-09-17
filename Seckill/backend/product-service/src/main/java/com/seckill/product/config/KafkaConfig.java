package com.seckill.product.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${seckill.kafka.topic}")
    private String seckillTopic;

    @Value("${seckill.kafka.dead-letter-topic}")
    private String deadLetterTopic;

    @Bean
    public NewTopic seckillTopic() {
        return TopicBuilder.name(seckillTopic)
                .partitions(8)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic deadLetterTopic() {
        return TopicBuilder.name(deadLetterTopic)
                .partitions(8)
                .replicas(1)
                .build();
    }
}