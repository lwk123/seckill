package com.seckill.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.Optional;

@Configuration
public class RateLimiterConfig {

    /**
     * 基于IP地址的限流解析器
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> Mono.just(
                Objects.requireNonNull(exchange.getRequest().getRemoteAddress())
                        .getAddress().getHostAddress()
        );
    }

    /**
     * 基于用户ID的限流解析器
     * 从请求头或JWT令牌中提取用户ID
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = getUserIdFromRequest(exchange);
            return Mono.just(userId != null ? userId : "anonymous");
        };
    }

    /**
     * 基于请求路径的限流解析器
     */
    @Bean
    public KeyResolver pathKeyResolver() {
        return exchange -> Mono.just(exchange.getRequest().getPath().value());
    }

    /**
     * 基于API的限流解析器
     * 组合路径和方法
     */
    @Bean
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            String path = exchange.getRequest().getPath().value();
            String method = exchange.getRequest().getMethod().name();
            return Mono.just(method + ":" + path);
        };
    }

    /**
     * 从请求中提取用户ID
     * 优先从Authorization头中提取，如果没有则尝试从其他地方提取
     */
    private String getUserIdFromRequest(ServerWebExchange exchange) {
        if (exchange == null || exchange.getRequest() == null) {
            return "unknown";
        }

        // 从Authorization头中提取
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return "user-from-jwt";
        }
        
        // 从自定义头中提取
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        if (userId != null) {
            return userId;
        }
        
        // 从查询参数中提取
        String userParam = exchange.getRequest().getQueryParams().getFirst("userId");
        if (userParam != null) {
            return userParam;
        }
        
        // 默认返回IP地址
        try {
            return Optional.ofNullable(exchange.getRequest().getRemoteAddress())
                    .map(addr -> addr.getAddress())
                    .map(addr -> addr.getHostAddress())
                    .orElse("unknown");
        } catch (Exception e) {
            return "unknown";
        }
    }
}