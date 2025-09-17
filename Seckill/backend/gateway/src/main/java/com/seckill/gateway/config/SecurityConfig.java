package com.seckill.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.cors.reactive.CorsUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${security.cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${security.cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS}")
    private String allowedMethods;

    @Value("${security.cors.allowed-headers:*}")
    private String allowedHeaders;

    @Value("${security.cors.allow-credentials:true}")
    private boolean allowCredentials;

    @Value("${security.cors.max-age:3600}")
    private long maxAge;

    @Value("${security.api-signature.enabled:false}")
    private boolean apiSignatureEnabled;

    @Value("${security.api-signature.header-name:X-API-Signature}")
    private String signatureHeaderName;

    @Value("${security.api-signature.secret-key:your-secret-key-here}")
    private String secretKey;

    @Value("${security.api-signature.expiration-seconds:300}")
    private int expirationSeconds;

    /**
     * CORS配置过滤器
     */
    @Bean
    public WebFilter corsFilter() {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            if (CorsUtils.isCorsRequest(request)) {
                ServerHttpResponse response = exchange.getResponse();
                HttpHeaders headers = response.getHeaders();
                
                headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, getAllowedOriginsHeader(exchange));
                headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, allowedMethods);
                headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, allowedHeaders);
                headers.add(HttpHeaders.ACCESS_CONTROL_MAX_AGE, String.valueOf(maxAge));
                
                if (allowCredentials) {
                    headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
                }
                
                if (request.getMethod() == HttpMethod.OPTIONS) {
                    response.setStatusCode(HttpStatus.OK);
                    return Mono.empty();
                }
            }
            
            return chain.filter(exchange);
        };
    }

    /**
     * API签名验证过滤器
     */
    @Bean
    public WebFilter apiSignatureFilter() {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            if (!apiSignatureEnabled) {
                return chain.filter(exchange);
            }
            
            ServerHttpRequest request = exchange.getRequest();
            
            // 跳过OPTIONS请求
            if (request.getMethod() == HttpMethod.OPTIONS) {
                return chain.filter(exchange);
            }
            
            // 跳过不需要验证的路径
            String path = request.getPath().value();
            if (isExcludedPath(path)) {
                return chain.filter(exchange);
            }
            
            // 验证签名
            String signature = request.getHeaders().getFirst(signatureHeaderName);
            String timestamp = request.getHeaders().getFirst("X-Timestamp");
            
            if (signature == null || timestamp == null) {
                return unauthorizedResponse(exchange);
            }
            
            // 验证时间戳是否过期
            try {
                long requestTime = Long.parseLong(timestamp);
                long currentTime = System.currentTimeMillis() / 1000;
                
                if (currentTime - requestTime > expirationSeconds) {
                    return unauthorizedResponse(exchange);
                }
                
                // TODO: 实现实际的签名验证逻辑
                // 这里应该根据请求参数、路径、时间戳等生成签名，并与请求中的签名进行比对
                // 如果签名不匹配，返回未授权响应
                
                // 假设验证通过
                return chain.filter(exchange);
                
            } catch (NumberFormatException e) {
                return unauthorizedResponse(exchange);
            }
        };
    }

    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }

    /**
     * 获取允许的源头域名
     */
    private String getAllowedOriginsHeader(ServerWebExchange exchange) {
        if ("*".equals(allowedOrigins)) {
            // 如果允许所有源，并且允许凭证，则需要返回实际的源而不是*
            if (allowCredentials) {
                String origin = exchange.getRequest().getHeaders().getOrigin();
                return origin != null ? origin : "";
            }
            return "*";
        }
        return allowedOrigins;
    }

    /**
     * 检查是否是排除验证的路径
     */
    private boolean isExcludedPath(String path) {
        List<String> excludedPaths = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register",
            "/actuator",
            "/fallback"
        );
        
        for (String excludedPath : excludedPaths) {
            if (path.startsWith(excludedPath)) {
                return true;
            }
        }
        
        return false;
    }
}