package com.seckill.product.mapper;

import com.seckill.product.entity.SeckillProduct;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillProductMapper {
    @Select("SELECT * FROM seckill_products WHERE id = #{id}")
    SeckillProduct selectById(Long id);

    @Select("SELECT * FROM seckill_products WHERE seckill_id = #{seckillId}")
    SeckillProduct selectBySeckillId(Long seckillId);

    @Update("UPDATE seckill_products SET stock_count = stock_count - 1 WHERE id = #{id} AND stock_count > 0")
    int reduceStock(Long id);

    @Update("UPDATE seckill_products SET stock_count = #{stockCount} WHERE id = #{id}")
    int updateStock(@Param("id") Long id, @Param("stockCount") Integer stockCount);

    @Select("SELECT * FROM seckill_products WHERE start_time <= NOW() AND end_time >= NOW()")
    List<SeckillProduct> selectActiveSeckillProducts();
    
    @Select("SELECT * FROM seckill_products WHERE start_time BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL #{seconds} SECOND)")
    List<SeckillProduct> selectUpcomingSeckillProducts(int seconds);

    @Select("SELECT * FROM seckill_products")
    List<SeckillProduct> selectAll();

    @Select("SELECT SUM(stock_count) FROM seckill_products")
    int sumStockCount();
}