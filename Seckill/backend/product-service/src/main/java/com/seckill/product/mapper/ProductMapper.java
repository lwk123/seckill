package com.seckill.product.mapper;

import com.seckill.product.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {
    @Select("SELECT * FROM products WHERE id = #{id}")
    Product selectById(Long id);

    @Select("SELECT * FROM products")
    List<Product> selectAll();

    @Update("UPDATE products SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int reduceStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Update("UPDATE products SET stock = stock + #{quantity} WHERE id = #{productId}")
    int increaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Select("SELECT stock FROM products WHERE id = #{productId}")
    Integer getStock(Long productId);

    @Select("SELECT * FROM products WHERE status = 1")
    List<Product> selectActiveProducts();
}