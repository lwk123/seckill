package com.seckill.product.controller;

import com.seckill.product.entity.Product;
import com.seckill.product.entity.SeckillProduct;
import com.seckill.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Product>> getActiveProducts() {
        return ResponseEntity.ok(productService.getActiveProducts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
    
    @GetMapping("/seckill/active")
    public ResponseEntity<List<SeckillProduct>> getActiveSeckillProducts() {
        return ResponseEntity.ok(productService.getActiveSeckillProducts());
    }
    
    @GetMapping("/seckill/{id}")
    public ResponseEntity<SeckillProduct> getSeckillProductById(@PathVariable Long id) {
        SeckillProduct seckillProduct = productService.getSeckillProductById(id);
        if (seckillProduct == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(seckillProduct);
    }
    
    @PostMapping("/seckill/{seckillId}")
    public ResponseEntity<String> seckill(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long seckillId) {
        
        boolean success = productService.seckill(userId, seckillId);
        if (success) {
            return ResponseEntity.ok("秒杀请求已接受，处理中...");
        } else {
            return ResponseEntity.badRequest().body("秒杀失败，库存不足或活动已结束");
        }
    }
}