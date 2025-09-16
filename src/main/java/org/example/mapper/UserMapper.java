package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.model.User;
import org.example.model.Friendship;
import org.example.model.Message;

import java.util.List;

public interface UserMapper {
    // 根据用户名查找用户
    User findByUsername(@Param("username") String username);
    
    // 插入新用户
    int insertUser(User user);
    
    // 根据邮箱查找用户
    User findByEmail(@Param("email") String email);
    
    // 根据用户ID查找用户
    User findById(@Param("id") Long id);
    
    // 查找所有用户
    List<User> findAllUsers();
    
    // 插入好友关系
    int insertFriendship(Friendship friendship);
    
    // 根据用户ID查找好友关系
    List<Friendship> findFriendshipsByUserId(@Param("userId") Long userId);
    
    // 更新好友关系状态
    int updateFriendshipStatus(@Param("userId") Long userId, @Param("friendId") Long friendId, @Param("status") String status);
    
    // 根据ID查找好友关系
    Friendship findFriendshipById(@Param("id") Long id);
    
    // 删除好友关系
    int deleteFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);
    
    // 插入消息
    int insertMessage(Message message);
    
    // 根据接收者ID查找消息
    List<Message> findMessagesByReceiverId(@Param("receiverId") Long receiverId);
}