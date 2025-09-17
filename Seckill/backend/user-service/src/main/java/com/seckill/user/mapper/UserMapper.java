package com.seckill.user.mapper;

import com.seckill.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<User> findByUsername(@Param("username") String username);
    Optional<User> findByEmail(@Param("email") String email);
    int existsByUsername(@Param("username") String username);
    int existsByEmail(@Param("email") String email);
    void save(User user);
}