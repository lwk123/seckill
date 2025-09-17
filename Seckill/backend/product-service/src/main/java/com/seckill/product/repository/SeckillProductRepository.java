package com.seckill.product.repository;

import com.seckill.product.entity.SeckillProduct;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SeckillProductRepository {
    List<SeckillProduct> findUpcomingSeckillProducts(int limit);
    SeckillProduct findById(Long id);
    int save(SeckillProduct seckillProduct);
    int update(SeckillProduct seckillProduct);
    int deleteById(Long id);
}