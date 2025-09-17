package com.seckill.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/product")
    public Mono<ResponseEntity<Map<String, Object>>> productFallback(ServerWebExchange exchange) {
        return createFallbackResponse(exchange, "商品服务暂时不可用，请稍后再试");
    }

    @GetMapping("/order")
    public Mono<ResponseEntity<Map<String, Object>>> orderFallback(ServerWebExchange exchange) {
        return createFallbackResponse(exchange, "订单服务暂时不可用，请稍后再试");
    }

    @GetMapping("/user")
    public Mono<ResponseEntity<Map<String, Object>>> userFallback(ServerWebExchange exchange) {
        return createFallbackResponse(exchange, "用户服务暂时不可用，请稍后再试");
    }

    @GetMapping("/seckill")
    public Mono<ResponseEntity<Map<String, Object>>> seckillFallback(ServerWebExchange exchange) {
        return createFallbackResponse(exchange, "秒杀服务暂时不可用，请稍后再试");
    }

    @GetMapping
    public Mono<ResponseEntity<Map<String, Object>>> defaultFallback(ServerWebExchange exchange) {
        return createFallbackResponse(exchange, "服务暂时不可用，请稍后再试");
    }

    private Mono<ResponseEntity<Map<String, Object>>> createFallbackResponse(ServerWebExchange exchange, String message) {
        String path = exchange.getRequest().getPath().value();
        String method = exchange.getRequest().getMethod().name();
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("message", message);
        response.put("path", path);
        response.put("method", method);
        response.put("timestamp", System.currentTimeMillis());
        
        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response));
    }
}