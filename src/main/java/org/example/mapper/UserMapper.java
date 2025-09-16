package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.model.User;

public interface UserMapper {
    // 根据用户名查找用户
    User findByUsername(@Param("username") String username);
    
    // 插入新用户
    int insertUser(User user);
    
    // 根据邮箱查找用户
    User findByEmail(@Param("email") String email);
}