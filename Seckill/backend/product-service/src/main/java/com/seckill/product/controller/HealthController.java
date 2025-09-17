package com.seckill.product.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.SQLException;

@RestController
@RequestMapping("/actuator/health")
public class HealthController implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RedisConnectionFactory redisConnectionFactory;

    @Override
    @GetMapping
    public Health health() {
        // 检查数据库连接
        try {
            dataSource.getConnection().close();
        } catch (SQLException e) {
            return Health.down().withDetail("database", "unavailable").build();
        }

        // 检查Redis连接
        try {
            redisConnectionFactory.getConnection().close();
        } catch (Exception e) {
            return Health.down().withDetail("redis", "unavailable").build();
        }

        return Health.up().build();
    }

    @GetMapping("/readiness")
    public Health readiness() {
        // 就绪检查可以包含更多的依赖检查
        return health();
    }

    @GetMapping("/liveness")
    public Health liveness() {
        // 存活检查通常只检查应用本身是否运行
        return Health.up().build();
    }
}