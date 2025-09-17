package com.seckill.order.controller;

import com.seckill.order.entity.Order;
import com.seckill.order.entity.SeckillOrder;
import com.seckill.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    @GetMapping
    public ResponseEntity<List<Order>> getUserOrders(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getUserOrdersByStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Integer status) {
        return ResponseEntity.ok(orderService.getUserOrdersByStatus(userId, status));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        
        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }
    
    @GetMapping("/seckill")
    public ResponseEntity<List<SeckillOrder>> getUserSeckillOrders(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(orderService.getUserSeckillOrders(userId));
    }
    
    @PostMapping("/{orderId}/pay")
    public ResponseEntity<String> payOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return ResponseEntity.notFound().build();
        }
        
        boolean success = orderService.payOrder(orderId);
        if (success) {
            return ResponseEntity.ok("Order payment successful");
        } else {
            return ResponseEntity.badRequest().body("Order payment failed");
        }
    }
}