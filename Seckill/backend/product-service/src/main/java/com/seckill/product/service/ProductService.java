package com.seckill.product.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.seckill.product.entity.Product;
import com.seckill.product.entity.SeckillProduct;
import com.seckill.product.exception.ProductNotFoundException;
import com.seckill.product.mapper.ProductMapper;
import com.seckill.product.mapper.SeckillProductMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;
    
    @Autowired 
    private SeckillProductMapper seckillProductMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    public List<Product> getAllProducts() {
        return productMapper.selectAll();
    }
    
    public List<Product> getActiveProducts() {
        return productMapper.selectActiveProducts();
    }
    
    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        return product;
    }
    
    public List<SeckillProduct> getActiveSeckillProducts() {
        return seckillProductMapper.selectActiveSeckillProducts();
    }
    
    public SeckillProduct getSeckillProductById(Long id) {
        return seckillProductMapper.selectById(id);
    }
    
    @Transactional
    public boolean seckill(Long userId, Long seckillId) {
        SeckillProduct seckillProduct = seckillProductMapper.selectById(seckillId);
        if (seckillProduct == null) {
            return false;
        }
        
        // 检查秒杀时间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(seckillProduct.getStartTime()) || now.isAfter(seckillProduct.getEndTime())) {
            return false;
        }
        
        // 使用Redis预减库存
        String stockKey = "seckill:stock:" + seckillId;
        Long stock = redisTemplate.opsForValue().decrement(stockKey);
        if (stock == null || stock < 0) {
            // 库存不足，恢复Redis库存
            if (stock != null) {
                redisTemplate.opsForValue().increment(stockKey);
            }
            return false;
        }
        
        // 发送秒杀消息到Kafka
        String message = userId + ":" + seckillId;
        kafkaTemplate.send("seckill-events", message);
        
        return true;
    }
    
    // 预热Redis库存
    public void warmUpRedisStock() {
        List<SeckillProduct> seckillProducts = seckillProductMapper.selectAll();
        for (SeckillProduct sp : seckillProducts) {
            String stockKey = "seckill:stock:" + sp.getId();
            redisTemplate.opsForValue().set(stockKey, sp.getStockCount());
        }
    }
}