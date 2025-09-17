package com.seckill.product.config;

import com.seckill.product.mapper.SeckillProductMapper;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.atomic.AtomicLong;

@Configuration
public class MetricsConfig {

    @Autowired
    private SeckillProductMapper seckillProductMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Bean
    public AtomicLong seckillSuccessCounter() {
        return new AtomicLong(0);
    }

    @Bean
    public AtomicLong seckillFailCounter() {
        return new AtomicLong(0);
    }

    @Bean
    public Timer seckillProcessTimer(MeterRegistry registry) {
        return Timer.builder("seckill.process.time")
                .description("Time taken to process seckill request")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    @Bean
    public Gauge seckillStockGauge(MeterRegistry registry) {
        return Gauge.builder("seckill.stock.remaining", () -> (Number)seckillProductMapper.sumStockCount())
                .description("Remaining seckill stock count")
                .register(registry);
    }

    @Bean
    public Gauge redisConnectionGauge(MeterRegistry registry) {
        return Gauge.builder("redis.connections.active", () -> {
            try {
                return redisTemplate.getConnectionFactory().getConnection().ping() != null ? 1 : 0;
            } catch (Exception e) {
                return 0;
            }
        })
        .description("Redis connection status")
        .register(registry);
    }
}