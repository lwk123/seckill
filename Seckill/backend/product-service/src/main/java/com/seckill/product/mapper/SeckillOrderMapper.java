package com.seckill.product.mapper;

import com.seckill.product.entity.SeckillOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SeckillOrderMapper {
    int save(SeckillOrder seckillOrder);
    SeckillOrder findById(Long id);
    int update(SeckillOrder seckillOrder);
    int deleteById(Long id);
}