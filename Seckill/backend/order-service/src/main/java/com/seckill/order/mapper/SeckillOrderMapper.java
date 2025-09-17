package com.seckill.order.mapper;

import java.util.Optional;
import com.seckill.order.entity.SeckillOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillOrderMapper {
    @Insert("INSERT INTO seckill_orders(user_id, seckill_id, order_id, status, create_time) " +
            "VALUES(#{userId}, #{seckillId}, #{orderId}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SeckillOrder order);

    @Select("SELECT * FROM seckill_orders WHERE id = #{id}")
    SeckillOrder selectById(Long id);

    @Select("SELECT * FROM seckill_orders WHERE user_id = #{userId} AND seckill_id = #{seckillId}")
    SeckillOrder selectByUserIdAndSeckillId(@Param("userId") Long userId, @Param("seckillId") Long seckillId);

    @Update("UPDATE seckill_orders SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Select("SELECT * FROM seckill_orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<SeckillOrder> selectByUserId(Long userId);

    @Select("SELECT * FROM seckill_orders WHERE order_id = #{orderId}")
    SeckillOrder selectByOrderId(Long orderId);
}