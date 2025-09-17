package com.seckill.order.service;

import java.util.Objects;
import java.util.Optional;
import com.seckill.order.entity.Order;
import com.seckill.order.entity.SeckillOrder;
import com.seckill.order.mapper.OrderMapper;
import com.seckill.order.mapper.SeckillOrderMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    
    private final OrderMapper orderMapper;
    private final SeckillOrderMapper seckillOrderMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductServiceClient productServiceClient;

    public OrderService(OrderMapper orderMapper, 
                      SeckillOrderMapper seckillOrderMapper,
                      RedisTemplate<String, Object> redisTemplate,
                      ProductServiceClient productServiceClient) {
        this.orderMapper = Objects.requireNonNull(orderMapper, "orderMapper must not be null");
        this.seckillOrderMapper = Objects.requireNonNull(seckillOrderMapper, "seckillOrderMapper must not be null");
        
        // 创建一个新的RedisTemplate实例，避免直接使用传入的引用
        RedisTemplate<String, Object> newTemplate = new RedisTemplate<>();
        newTemplate.setConnectionFactory(Objects.requireNonNull(redisTemplate, "redisTemplate must not be null").getConnectionFactory());
        newTemplate.afterPropertiesSet(); // 初始化模板
        this.redisTemplate = newTemplate;
        
        this.productServiceClient = Objects.requireNonNull(productServiceClient, "productServiceClient must not be null");
    }
    
    public List<Order> getUserOrders(Long userId) {
        return orderMapper.selectByUserId(userId);
    }
    
    public List<Order> getUserOrdersByStatus(Long userId, Integer status) {
        return orderMapper.selectByUserIdAndStatus(userId, status);
    }
    
    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }
    
    public List<SeckillOrder> getUserSeckillOrders(Long userId) {
        return seckillOrderMapper.selectByUserId(userId);
    }
    
    @Transactional
    public boolean createSeckillOrder(Long userId, Long seckillId) {
        // 检查是否已经秒杀过
        if (seckillOrderMapper.selectByUserIdAndSeckillId(userId, seckillId) != null) {
            return false;
        }
        
        // 获取秒杀商品信息
        Object productInfo = redisTemplate.opsForValue().get("seckill:product:" + seckillId);
        if (productInfo == null) {
            // 从商品服务获取信息
            productInfo = productServiceClient.getSeckillProductInfo(seckillId);
            if (productInfo == null) {
                return false;
            }
            redisTemplate.opsForValue().set("seckill:product:" + seckillId, productInfo);
        }
        
        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(extractProductId(productInfo));
        order.setOrderPrice(extractSeckillPrice(productInfo));
        order.setStatus(1); // 待支付
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        
        // 创建秒杀订单
        SeckillOrder seckillOrder = new SeckillOrder();
        seckillOrder.setUserId(userId);
        seckillOrder.setSeckillId(seckillId);
        seckillOrder.setOrderId(order.getId());
        seckillOrder.setStatus(1); // 秒杀成功
        seckillOrderMapper.insert(seckillOrder);
        
        return true;
    }
    
    @Transactional
    public boolean payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 1) { // 不是待支付状态
            return false;
        }
        
        order.setStatus(2); // 已支付
        order.setPayTime(LocalDateTime.now());
        orderMapper.update(order);
        
        // 更新秒杀订单状态
        SeckillOrder seckillOrder = seckillOrderMapper.selectByOrderId(orderId);
        if (seckillOrder != null) {
            seckillOrder.setStatus(2); // 已支付
            seckillOrderMapper.updateStatus(seckillOrder.getId(), seckillOrder.getStatus());
        }
        
        return true;
    }
    
    private Long extractProductId(Object productInfo) {
        // 实际实现中需要根据productInfo的结构提取productId
        return 1L; // 示例
    }
    
    private BigDecimal extractSeckillPrice(Object productInfo) {
        // 实际实现中需要根据productInfo的结构提取秒杀价格
        return new BigDecimal("6999.00"); // 示例
    }
}