package com.seckill.order.mapper;

import com.seckill.order.entity.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {
    @Insert("INSERT INTO orders(user_id, product_id, order_price, status, create_time, pay_time) " +
            "VALUES(#{userId}, #{productId}, #{orderPrice}, #{status}, #{createTime}, #{payTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Select("SELECT * FROM orders WHERE id = #{id}")
    Order selectById(Long id);

    @Select("SELECT * FROM orders WHERE user_id = #{userId}")
    List<Order> selectByUserId(Long userId);

    @Select("SELECT * FROM orders WHERE user_id = #{userId} AND status = #{status}")
    List<Order> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Update("UPDATE orders SET status = #{status}, pay_time = #{payTime} WHERE id = #{id}")
    int update(Order order);

    @Select("SELECT * FROM orders WHERE user_id = #{userId} AND product_id = #{productId}")
    Order selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
}