package com.seckill.product.controller;

import com.seckill.product.entity.SeckillProduct;
import com.seckill.product.service.SeckillService;
import com.seckill.product.util.DistributedLockUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    @PostMapping("/{seckillId}")
    public ResponseEntity<Map<String, Object>> seckill(
            @PathVariable Long seckillId,
            @RequestHeader(value = "X-User-ID", required = false) Long userId) {
        
        if (userId == null) {
            return ResponseEntity.badRequest().body(createErrorResponse("用户未登录"));
        }

        // 获取分布式锁，防止用户重复秒杀
        String lockKey = "seckill:user:" + userId + ":" + seckillId;
        String requestId = "seckill-" + System.currentTimeMillis();
        
        try {
            if (!distributedLockUtil.tryLock(lockKey, requestId, 3)) {
                return ResponseEntity.badRequest().body(createErrorResponse("操作太频繁，请稍后再试"));
            }

            // 执行秒杀逻辑
            SeckillProduct seckillProduct = seckillService.processSeckill(seckillId, userId);
            
            if (seckillProduct != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("seckillId", seckillId);
                result.put("orderId", seckillProduct.getOrderId());
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(createErrorResponse("秒杀失败，商品已售罄"));
            }
        } finally {
            distributedLockUtil.releaseLock(lockKey, requestId);
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}